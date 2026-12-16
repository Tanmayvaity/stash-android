package io.github.tanmayvaity.stash.feature.save.presentation

import io.github.tanmayvaity.stash.core.domain.model.toStoredCategoryId
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.UNSORTED_LABEL
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PrepareLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PreparedLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveLinkUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = SaveViewModel.Factory::class)
class SaveViewModel @AssistedInject constructor(
    @Assisted initialUrl: String?,
    private val categoryRepository: CategoryRepository,
    private val prepareLink: PrepareLinkUseCase,
    private val saveLink: SaveLinkUseCase,
    private val createCategory: CreateCategoryUseCase,
    private val observeCategories: ObserveCategoriesUseCase,
    private val getSaveOptions: GetSaveOptionsUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(initialUrl: String?): SaveViewModel
    }

    private val _state = MutableStateFlow(SaveUiState())
    val uiState: StateFlow<SaveUiState> = _state.asStateFlow()

    private val _effects = Channel<SaveEffect>(Channel.BUFFERED)
    val effects: Flow<SaveEffect> = _effects.receiveAsFlow()

    private var prepared: PreparedLink? = null
    private var lookup: Job? = null

    init {
        viewModelScope.launch {
            observeCategories().collect { categories ->
                _state.update { it.copy(categories = categories) }
            }
        }
        if (!initialUrl.isNullOrBlank()) onInputChange(initialUrl, pasted = false, debounce = false)
    }

    fun onInputChange(value: String) = onInputChange(value, pasted = false, debounce = true)

    fun onPaste(text: String?) {
        if (text.isNullOrBlank()) {
            _effects.trySend(SaveEffect.Message("Nothing to paste"))
        } else {
            onInputChange(text.trim(), pasted = true, debounce = false)
        }
    }

    private fun onInputChange(value: String, pasted: Boolean, debounce: Boolean) {
        lookup?.cancel()
        prepared = null
        if (value.isBlank()) {
            _state.update { it.copy(input = value, pasted = false, status = LookupStatus.Empty, preview = null, suggestion = null, tags = emptyList(), duplicateOf = null) }
            return
        }
        _state.update { it.copy(input = value, pasted = pasted, status = LookupStatus.Loading) }
        lookup = viewModelScope.launch {
            if (debounce) delay(DEBOUNCE_MS)
            val categories = categoryRepository.observeCategories().first()
            val result = prepareLink(value, categories, getSaveOptions())
            prepared = result
            _state.update { state ->
                if (result == null) {
                    state.copy(status = LookupStatus.Invalid, preview = null, suggestion = null, tags = emptyList(), duplicateOf = null)
                } else {
                    val suggestion = result.suggestion?.let { SuggestionUi(it.category, it.strength, it.reason, it.fromSiteRule) }
                    state.copy(
                        status = LookupStatus.Ready,
                        preview = PreviewUi(
                            domain = result.link.domain,
                            title = result.preview?.title ?: result.link.domain,
                            description = result.preview?.description,
                            readingMinutes = result.preview?.readingMinutes,
                            fetched = result.preview != null,
                            imageUrl = result.preview?.imageUrl,
                        ),
                        suggestion = suggestion,
                        selectedCategoryId = suggestion?.category?.id,
                        tags = result.tags,
                        duplicateOf = result.existing?.let { it.category?.name ?: UNSORTED_LABEL },
                    )
                }
            }
        }
    }

    /** Picks a category; picking the selected one again clears it (Unsorted). */
    fun onCategorySelected(id: Long) {
        val stored = id.toStoredCategoryId()
        _state.update { it.copy(selectedCategoryId = if (it.selectedCategoryId == stored) null else stored) }
    }

    fun onRemoveTag(tag: String) {
        _state.update { it.copy(tags = it.tags - tag) }
    }

    fun onCreateCategory(name: String, colorIndex: Int? = null, colorArgb: Int? = null) {
        viewModelScope.launch {
            when (val result = createCategory(name, colorIndex = colorIndex, colorArgb = colorArgb)) {
                is CreateCategoryResult.Created -> _state.update { it.copy(selectedCategoryId = result.category.id.toStoredCategoryId()) }
                is CreateCategoryResult.AlreadyExists -> _state.update { it.copy(selectedCategoryId = result.category.id.toStoredCategoryId()) }
                CreateCategoryResult.BlankName -> _effects.send(SaveEffect.Message("Give the category a name"))
                CreateCategoryResult.TooLong -> _effects.send(SaveEffect.Message("Keep the name under ${CreateCategoryUseCase.MAX_LENGTH} characters"))
            }
        }
    }

    fun onSave() {
        val state = _state.value
        val ready = prepared ?: return
        if (!state.canSave) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val suggestion = state.suggestion
            val result = saveLink(
                NewLink(
                    url = ready.link.url,
                    domain = ready.link.domain,
                    title = state.preview?.title ?: ready.link.domain,
                    description = state.preview?.description,
                    categoryId = state.selectedCategoryId,
                    autoSorted = suggestion != null && !suggestion.fromSiteRule && state.suggestedSelected,
                    tags = state.tags,
                    imageUrl = state.preview?.imageUrl,
                    imageChecked = state.preview?.fetched == true,
                ),
            )
            _state.update { it.copy(isSaving = false) }
            when (result) {
                is SaveResult.Saved -> _effects.send(SaveEffect.Saved("Saved to ${state.selectedCategory?.name ?: UNSORTED_LABEL}"))
                is SaveResult.Duplicate -> _state.update { it.copy(duplicateOf = result.existing.category?.name ?: UNSORTED_LABEL) }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MS = 600L
    }
}
