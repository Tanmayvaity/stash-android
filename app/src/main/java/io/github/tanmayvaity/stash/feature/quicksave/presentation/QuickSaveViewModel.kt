package io.github.tanmayvaity.stash.feature.quicksave.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.MoveLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PrepareLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveLinkUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Saves a link shared from another app straight away, sorted into the suggested category,
 * and lets the user change the category afterwards.
 */
@HiltViewModel(assistedFactory = QuickSaveViewModel.Factory::class)
class QuickSaveViewModel @AssistedInject constructor(
    @Assisted("text") sharedText: String?,
    @Assisted("subject") sharedSubject: String?,
    private val categoryRepository: CategoryRepository,
    private val prepareLink: PrepareLinkUseCase,
    private val saveLink: SaveLinkUseCase,
    private val moveLink: MoveLinkUseCase,
    private val getSaveOptions: GetSaveOptionsUseCase,
    private val settingsRepository: SettingsRepository,
    private val deleteLink: DeleteLinkUseCase,
    private val createCategory: CreateCategoryUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("text") sharedText: String?, @Assisted("subject") sharedSubject: String?): QuickSaveViewModel
    }

    private val _state = MutableStateFlow(QuickSaveUiState())
    val uiState: StateFlow<QuickSaveUiState> = _state.asStateFlow()

    private var linkId: Long? = null

    /** True when this sheet saved the link (it was not in Stash before). */
    private var savedHere = false

    private val saveJob = viewModelScope.launch { save(sharedText.orEmpty(), sharedSubject) }

    /**
     * Hands the shared link to the full Save screen: [open] gets its URL, or null when nothing
     * usable was shared. A link this sheet just saved is taken back first, so the Save screen
     * saves it once, with the category and tags picked there, instead of reporting a duplicate.
     * A link that was already in Stash before sharing stays as it is.
     */
    fun onOpenStash(open: (url: String?) -> Unit) {
        viewModelScope.launch {
            saveJob.join()
            val id = linkId
            if (savedHere && id != null) {
                deleteLink(id)
                savedHere = false
                linkId = null
            }
            open(_state.value.url.ifBlank { null })
        }
    }

    private suspend fun save(text: String, subject: String?) {
        val categories = categoryRepository.observeCategories().first()
        _state.update { it.copy(categories = categories) }
        // Duplicates are always detected here: saving twice from the share sheet is never wanted.
        val options = getSaveOptions().copy(warnDuplicates = true)
        val askFirst = settingsRepository.settings.first().askBeforeSorting
        val prepared = prepareLink(text, categories, options)
        if (prepared == null) {
            _state.update { it.copy(stage = QuickSaveStage.NoLink, title = text.take(80)) }
            return
        }
        val title = prepared.preview?.title ?: subject?.takeIf { it.isNotBlank() } ?: prepared.link.domain
        _state.update { it.copy(title = title, url = prepared.link.url, domain = prepared.link.domain) }

        prepared.existing?.let { existing ->
            linkId = existing.id
            _state.update {
                it.copy(stage = QuickSaveStage.Saved(existing.category, existing.autoSorted, alreadySaved = true))
            }
            return
        }

        val suggestion = prepared.suggestion
        val result = saveLink(
            NewLink(
                url = prepared.link.url,
                domain = prepared.link.domain,
                title = title,
                description = prepared.preview?.description,
                categoryId = suggestion?.category?.id,
                autoSorted = suggestion != null && !suggestion.fromSiteRule,
                tags = prepared.tags,
                imageUrl = prepared.preview?.imageUrl,
                imageChecked = prepared.preview != null,
            ),
        )
        when (result) {
            is SaveResult.Saved -> {
                linkId = result.id
                savedHere = true
                _state.update {
                    it.copy(
                        stage = QuickSaveStage.Saved(
                            suggestion?.category,
                            autoSorted = suggestion != null && !suggestion.fromSiteRule,
                            alreadySaved = false,
                        ),
                        // "Ask before sorting": open the category picker straight away.
                        changing = askFirst,
                    )
                }
            }
            is SaveResult.Duplicate -> {
                linkId = result.existing.id
                _state.update {
                    it.copy(stage = QuickSaveStage.Saved(result.existing.category, result.existing.autoSorted, alreadySaved = true))
                }
            }
        }
    }

    /**
     * The confirmation to show once the sheet closes and the user is back in the other app:
     * "Saved to Stash · Dev", "Already in Stash · Dev", or without the category when Unsorted.
     * Null when nothing ended up in Stash: no link was shared, the save has not finished, or
     * Open Stash took the link over to the Save screen.
     */
    fun closingMessage(): String? {
        if (linkId == null) return null
        val stage = _state.value.stage as? QuickSaveStage.Saved ?: return null
        val heading = if (stage.alreadySaved) "Already in Stash" else "Saved to Stash"
        return stage.category?.let { "$heading · ${it.name}" } ?: heading
    }

    fun onToggleChange() {
        _state.update { it.copy(changing = !it.changing) }
    }

    /** Makes a category from the sheet and moves the link into it (or into one of that name). */
    fun onCreateCategory(name: String, colorIndex: Int? = null, colorArgb: Int? = null) {
        viewModelScope.launch {
            val category = when (val result = createCategory(name, colorIndex = colorIndex, colorArgb = colorArgb)) {
                is CreateCategoryResult.Created -> result.category
                is CreateCategoryResult.AlreadyExists -> result.category
                else -> return@launch
            }
            _state.update { s -> if (s.categories.any { it.id == category.id }) s else s.copy(categories = s.categories + category) }
            onCategoryPicked(category.id)
        }
    }

    fun onCategoryPicked(categoryId: Long) {
        val id = linkId ?: return
        val category = _state.value.categories.find { it.id == categoryId } ?: return
        viewModelScope.launch {
            moveLink(id, category.id)
            _state.update { state ->
                val stage = state.stage as? QuickSaveStage.Saved ?: return@update state
                state.copy(stage = stage.copy(category = category, autoSorted = false), changing = false)
            }
        }
    }
}
