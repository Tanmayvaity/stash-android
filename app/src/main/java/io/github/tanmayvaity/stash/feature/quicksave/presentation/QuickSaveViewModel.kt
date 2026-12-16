package io.github.tanmayvaity.stash.feature.quicksave.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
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
 * Prepares a link shared from another app: reads the page, suggests a category and checks
 * whether it is already in Stash. Nothing is written until the user taps Save ([onConfirm]);
 * closing the sheet any other way saves nothing.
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
    private val createCategory: CreateCategoryUseCase,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("text") sharedText: String?, @Assisted("subject") sharedSubject: String?): QuickSaveViewModel
    }

    private val _state = MutableStateFlow(QuickSaveUiState())
    val uiState: StateFlow<QuickSaveUiState> = _state.asStateFlow()

    /** The link as it would be saved; null until prepared, or when nothing usable was shared. */
    private var pending: NewLink? = null

    /** The link already in Stash, and the category it is in, when it was saved before sharing. */
    private var existingId: Long? = null
    private var existingCategoryId: Long? = null

    /** What the sheet ended up doing, for the message shown once it closes. */
    private var outcome: String? = null

    private val prepareJob = viewModelScope.launch { prepare(sharedText.orEmpty(), sharedSubject) }

    /** Hands the shared link to the full Save screen, without saving anything here. */
    fun onOpenStash(open: (url: String?) -> Unit) {
        viewModelScope.launch {
            prepareJob.join()
            open(_state.value.url.ifBlank { null })
        }
    }

    /**
     * Save: saves the link into the chosen category (or, for a link already in Stash, moves it
     * if another category was picked), then calls [close]. Waits for the page to finish loading.
     */
    fun onConfirm(close: () -> Unit) {
        viewModelScope.launch {
            prepareJob.join()
            val stage = _state.value.stage as? QuickSaveStage.Ready
            if (stage != null) {
                val heading = confirm(stage)
                outcome = stage.category?.let { "$heading · ${it.name}" } ?: heading
            }
            close()
        }
    }

    private suspend fun confirm(stage: QuickSaveStage.Ready): String {
        existingId?.let { id ->
            val chosen = stage.category?.id
            if (chosen != null && chosen != existingCategoryId) {
                moveLink(id, chosen)
                return "Moved in Stash"
            }
            return "Already in Stash"
        }
        val link = pending ?: return "Already in Stash"
        val result = saveLink(link.copy(categoryId = stage.category?.id, autoSorted = stage.autoSorted && stage.category != null))
        return if (result is SaveResult.Saved) "Saved to Stash" else "Already in Stash"
    }

    private suspend fun prepare(text: String, subject: String?) {
        val categories = categoryRepository.observeCategories().first()
        // Unsorted is offered in the picker, but auto-sort only chooses among real categories.
        _state.update { it.copy(categories = categories + Category.unsorted()) }
        // Duplicates are always detected here: saving twice from the share sheet is never wanted.
        val options = getSaveOptions().copy(warnDuplicates = true)
        val suggest = settingsRepository.settings.first().suggestCategory
        val prepared = prepareLink(text, categories, options)
        if (prepared == null) {
            _state.update { it.copy(stage = QuickSaveStage.NoLink, title = text.take(80)) }
            return
        }
        val title = prepared.preview?.title ?: subject?.takeIf { it.isNotBlank() } ?: prepared.link.domain
        _state.update { it.copy(title = title, url = prepared.link.url, domain = prepared.link.domain) }

        prepared.existing?.let { existing ->
            existingId = existing.id
            existingCategoryId = existing.category?.id
            _state.update {
                it.copy(stage = QuickSaveStage.Ready(existing.category, existing.autoSorted, alreadySaved = true))
            }
            return
        }

        val suggestion = prepared.suggestion
        pending = NewLink(
            url = prepared.link.url,
            domain = prepared.link.domain,
            title = title,
            description = prepared.preview?.description,
            categoryId = null,
            autoSorted = false,
            tags = prepared.tags,
            imageUrl = prepared.preview?.imageUrl,
            imageChecked = prepared.preview != null,
        )
        // "Suggest a category" off: nothing is picked for the user and the picker opens instead.
        // A site rule is the user's own choice, so it still applies.
        val suggested = suggestion?.takeIf { suggest || it.fromSiteRule }
        _state.update {
            it.copy(
                stage = QuickSaveStage.Ready(
                    suggested?.category,
                    autoSorted = suggested != null && !suggested.fromSiteRule,
                    alreadySaved = false,
                ),
                changing = !suggest && suggested == null,
            )
        }
    }

    /**
     * The message to show once the sheet closes and the user is back in the other app, such as
     * "Saved to Stash · Dev". Null unless Save (or Done) was tapped: closing the sheet any other
     * way saves nothing and says nothing.
     */
    fun closingMessage(): String? = outcome

    fun onToggleChange() {
        _state.update { it.copy(changing = !it.changing) }
    }

    /** Makes a category from the sheet and picks it for the link. */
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

    /** Picks the category the link will be saved into; nothing is written until Save. */
    fun onCategoryPicked(categoryId: Long) {
        val picked = _state.value.categories.find { it.id == categoryId } ?: return
        val category = picked.takeUnless { it.isUnsorted }
        _state.update { state ->
            val stage = state.stage as? QuickSaveStage.Ready ?: return@update state
            state.copy(stage = stage.copy(category = category, autoSorted = false), changing = false)
        }
    }
}
