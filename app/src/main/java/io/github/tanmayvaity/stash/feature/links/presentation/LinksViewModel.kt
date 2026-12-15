package io.github.tanmayvaity.stash.feature.links.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import javax.inject.Inject

@HiltViewModel
class LinksViewModel @Inject constructor(
    observeLinkGroups: ObserveLinkGroupsUseCase,
    linkRepository: LinkRepository,
    categoryRepository: CategoryRepository,
    private val clock: Clock,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow<LinkFilter>(LinkFilter.All)

    val uiState: StateFlow<LinksUiState> = combine(
        observeLinkGroups(filter, query),
        categoryRepository.observeCategories(),
        linkRepository.observeLinkCount(),
        filter,
        query,
    ) { groups, categories, count, f, q ->
        LinksUiState(
            query = q,
            chips = chips(categories, f),
            groups = groups.map { g ->
                LinkGroupUi(
                    group = g.group,
                    links = g.links.map { link ->
                        LinkItemUi(
                            id = link.id,
                            title = link.title,
                            url = link.url,
                            domain = link.domain,
                            time = timeLabel(link.savedAt, clock),
                            category = link.category,
                            autoSorted = link.autoSorted,
                        )
                    },
                )
            },
            totalLinks = count,
            categoryCount = categories.size,
            isLoading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LinksUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterSelected(categoryId: Long?) {
        filter.value = categoryId?.let { LinkFilter.InCategory(it) } ?: LinkFilter.All
    }

    private fun chips(categories: List<Category>, selected: LinkFilter): List<FilterChipUi> {
        // A filter for a category that no longer exists falls back to All.
        val selectedId = (selected as? LinkFilter.InCategory)?.categoryId?.takeIf { id -> categories.any { it.id == id } }
        return listOf(FilterChipUi(null, "All", selectedId == null)) +
            categories.map { FilterChipUi(it.id, it.name, it.id == selectedId) }
    }
}
