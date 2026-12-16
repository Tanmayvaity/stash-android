package io.github.tanmayvaity.stash.feature.links.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.links.domain.LinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.core.model.CopyFormat
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FormatLinkTextUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareTarget
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import io.github.tanmayvaity.stash.feature.save.domain.usecase.FindNewClipboardLinkUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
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
    private val filterSelection: LinkFilterSelection,
    private val settingsRepository: SettingsRepository,
    private val findNewClipboardLink: FindNewClipboardLinkUseCase,
    private val formatLinkText: FormatLinkTextUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = filterSelection.filter
    private val sharingId = MutableStateFlow<Long?>(null)

    private val _effects = Channel<LinksEffect>(Channel.BUFFERED)

    /** One-off actions for the screen to carry out (clipboard, other apps). */
    val effects: Flow<LinksEffect> = _effects.receiveAsFlow()

    private val content = combine(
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
    }

    private val settings = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val uiState: StateFlow<LinksUiState> = combine(content, sharingId, settings) { state, id, s ->
        state.copy(
            sharing = id?.let { sharedId -> state.groups.flatMap { it.links }.find { it.id == sharedId } },
            autoSortEnabled = s.autoSort,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LinksUiState())

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterSelected(categoryId: Long?) {
        filterSelection.select(categoryId?.let { LinkFilter.InCategory(it) } ?: LinkFilter.All)
    }

    fun onCopy(item: LinkItemUi) {
        _effects.trySend(LinksEffect.CopyToClipboard(format(item, copyFormat), "Link copied"))
    }

    fun onShare(item: LinkItemUi) {
        sharingId.value = item.id
    }

    fun onDismissShare() {
        sharingId.value = null
    }

    fun onShareTarget(item: LinkItemUi, target: ShareTarget) {
        sharingId.value = null
        val effect = when (target) {
            ShareTarget.CopyLink -> LinksEffect.CopyToClipboard(format(item, copyFormat), "Link copied")
            ShareTarget.CopyMarkdown -> LinksEffect.CopyToClipboard(format(item, CopyFormat.Markdown), "Copied as Markdown")
            ShareTarget.Messages -> LinksEffect.SendMessage(format(item, CopyFormat.TitleAndUrl))
            ShareTarget.MoreApps -> LinksEffect.ShareText(format(item, CopyFormat.TitleAndUrl), item.title)
        }
        _effects.trySend(effect)
    }

    fun onOpen(item: LinkItemUi) {
        _effects.trySend(LinksEffect.OpenUrl(item.url))
    }

    private val copyFormat get() = settings.value.copyFormat

    private fun format(item: LinkItemUi, format: CopyFormat) =
        formatLinkText(item.title, item.url, format, item.category?.name, settings.value.includeCategory)

    private var lastClipboardText: String? = null

    /** Called when the screen resumes with the current clipboard text; may offer to save it. */
    fun onClipboardText(text: String?) {
        if (text.isNullOrBlank() || text == lastClipboardText) return
        lastClipboardText = text
        viewModelScope.launch {
            if (!settingsRepository.settings.first().offerClipboardLinks) return@launch
            findNewClipboardLink(text)?.let { _effects.send(LinksEffect.OfferClipboardLink(it)) }
        }
    }

    private fun chips(categories: List<Category>, selected: LinkFilter): List<FilterChipUi> {
        // A filter for a category that no longer exists falls back to All.
        val selectedId = (selected as? LinkFilter.InCategory)?.categoryId?.takeIf { id -> categories.any { it.id == id } }
        return listOf(FilterChipUi(null, "All", selectedId == null)) +
            categories.map { FilterChipUi(it.id, it.name, it.id == selectedId, it.colors.accent) }
    }
}
