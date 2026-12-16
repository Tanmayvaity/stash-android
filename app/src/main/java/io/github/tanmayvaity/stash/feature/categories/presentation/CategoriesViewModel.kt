package io.github.tanmayvaity.stash.feature.categories.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.DeleteCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.DeleteSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetCategoryPinnedUseCase
import io.github.tanmayvaity.stash.feature.links.domain.LinkFilterSelection
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    observeCategories: ObserveCategoriesUseCase,
    siteRuleRepository: SiteRuleRepository,
    linkRepository: LinkRepository,
    private val createCategory: CreateCategoryUseCase,
    private val renameCategory: RenameCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val addSiteRule: AddSiteRuleUseCase,
    private val deleteSiteRule: DeleteSiteRuleUseCase,
    private val filterSelection: LinkFilterSelection,
    private val settingsRepository: SettingsRepository,
    private val setCategoryPinned: SetCategoryPinnedUseCase,
) : ViewModel() {

    val uiState: StateFlow<CategoriesUiState> = combine(
        observeCategories.withCounts(),
        siteRuleRepository.observeRules(),
        linkRepository.observeLinkCount(),
        settingsRepository.settings,
    ) { categories, rules, count, settings -> CategoriesUiState(categories, rules, count, settings.autoSort) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoriesUiState())

    private val _effects = Channel<CategoriesEffect>(Channel.BUFFERED)
    val effects: Flow<CategoriesEffect> = _effects.receiveAsFlow()

    fun onShowLinks(categoryId: Long) {
        _effects.trySend(CategoriesEffect.OpenCategory(categoryId))
    }

    fun onCreate(name: String, colorIndex: Int? = null, colorArgb: Int? = null) = launch {
        when (val result = createCategory(name, colorIndex = colorIndex, colorArgb = colorArgb)) {
            is CreateCategoryResult.Created -> Unit
            is CreateCategoryResult.AlreadyExists -> message("${result.category.name} already exists")
            CreateCategoryResult.BlankName -> message("Give the category a name")
            CreateCategoryResult.TooLong -> message("Keep the name under ${CreateCategoryUseCase.MAX_LENGTH} characters")
        }
    }

    fun onRename(id: Long, name: String, colorIndex: Int? = null, colorArgb: Int? = null) = launch {
        when (renameCategory(id, name, colorIndex, colorArgb)) {
            RenameResult.Renamed -> Unit
            RenameResult.BlankName -> message("Give the category a name")
            RenameResult.TooLong -> message("Keep the name under ${CreateCategoryUseCase.MAX_LENGTH} characters")
            RenameResult.Unchangeable -> message(UNSORTED_LOCKED)
            RenameResult.NameTaken -> message("Another category already has that name")
        }
    }

    fun onDelete(id: Long) = launch {
        if (id == Category.UNSORTED_ID) return@launch message(UNSORTED_LOCKED)
        val name = uiState.value.categories.find { it.category.id == id }?.category?.name
        deleteCategory(id)
        if (filterSelection.filter.value == LinkFilter.InCategory(id)) filterSelection.select(LinkFilter.All)
        if (name != null) message("Deleted $name")
    }

    fun onAddRule(site: String, categoryId: Long) = launch {
        when (addSiteRule(site, categoryId)) {
            is AddSiteRuleResult.Added -> Unit
            AddSiteRuleResult.InvalidSite -> message("Enter a site like youtube.com")
        }
    }

    fun onDeleteRule(id: Long) = launch { deleteSiteRule(id) }

    /** Shows the category's filter on the home screen, or takes it off. */
    fun onTogglePinned(id: Long) = launch {
        val category = uiState.value.categories.find { it.category.id == id }?.category ?: return@launch
        setCategoryPinned(id, !category.pinned)
        message(if (category.pinned) "${category.name} removed from home" else "${category.name} shows on home")
    }

    fun onAutoSortChange(on: Boolean) = launch { settingsRepository.setToggle(Toggle.AutoSort, on) }

    private companion object {
        const val UNSORTED_LOCKED = "Unsorted can't be edited or deleted"
    }

    private suspend fun message(text: String) = _effects.send(CategoriesEffect.Message(text))

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
