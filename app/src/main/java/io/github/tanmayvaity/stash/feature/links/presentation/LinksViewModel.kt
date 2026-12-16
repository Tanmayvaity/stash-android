package io.github.tanmayvaity.stash.feature.links.presentation

import io.github.tanmayvaity.stash.feature.links.presentation.move.MoveSheetUi
import io.github.tanmayvaity.stash.feature.links.presentation.move.LinkMoving
import io.github.tanmayvaity.stash.feature.browser.domain.usecase.DecideLinkOpeningUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.RestoreLinksUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import io.github.tanmayvaity.stash.feature.links.domain.LinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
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
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.SetLinkLayoutUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetPinnedCategoriesUseCase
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
    observeCategories: ObserveCategoriesUseCase,
    private val filterSelection: LinkFilterSelection,
    private val settingsRepository: SettingsRepository,
    private val findNewClipboardLink: FindNewClipboardLinkUseCase,
    private val formatLinkText: FormatLinkTextUseCase,
    private val deleteLinks: DeleteLinksUseCase,
    private val restoreLinks: RestoreLinksUseCase,
    private val setLinkLayout: SetLinkLayoutUseCase,
    private val setPinnedCategories: SetPinnedCategoriesUseCase,
    private val decideLinkOpening: DecideLinkOpeningUseCase,
    private val moving: LinkMoving,
    private val clock: Clock,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = filterSelection.filter
    private val sharingId = MutableStateFlow<Long?>(null)
    private val selection = MutableStateFlow<Set<Long>>(emptySet())

    /** The last links deleted, kept until the next delete so Undo can put them back. */
    private var lastDeleted: List<Link> = emptyList()

    private val _effects = Channel<LinksEffect>(Channel.BUFFERED)

    /** One-off actions for the screen to carry out (clipboard, other apps). */
    val effects: Flow<LinksEffect> = _effects.receiveAsFlow()

    private val content = combine(
        observeLinkGroups(filter, query),
        observeCategories(),
        linkRepository.observeLinkCount(),
        filter,
        query,
    ) { groups, categories, count, f, q ->
        LinksUiState(
            query = q,
            chips = chips(categories, f),
            categories = categories,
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
                            imageUrl = link.imageUrl,
                        )
                    },
                )
            },
            totalLinks = count,
            categoryCount = categories.count { !it.isUnsorted },
            isLoading = false,
        )
    }

    private val settings = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val uiState: StateFlow<LinksUiState> = combine(content, sharingId, settings, selection) { state, id, s, selected ->
        state.copy(
            sharing = id?.let { sharedId -> state.groups.flatMap { it.links }.find { it.id == sharedId } },
            autoSortEnabled = s.autoSort,
            layout = s.linkLayout,
            groups = if (s.fetchPreviews) state.groups else state.groups.map { g -> g.copy(links = g.links.map { it.copy(imageUrl = null) }) },
            // Links that left the list (deleted, filtered out) drop out of the selection.
            selectedIds = selected intersect state.visibleIds,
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

    /** A long press starts selection mode with [item] ticked, or toggles it when already selecting. */
    fun onLongPress(item: LinkItemUi) = onToggleSelected(item)

    fun onToggleSelected(item: LinkItemUi) {
        selection.value = uiState.value.selectedIds.let { if (item.id in it) it - item.id else it + item.id }
    }

    /** Ticks every link on screen, or clears the selection when they are all ticked already. */
    fun onSelectAll() {
        val state = uiState.value
        selection.value = if (state.allSelected) emptySet() else state.visibleIds
    }

    fun onClearSelection() {
        selection.value = emptySet()
    }

    /** The Move to… sheet, open while links are being moved. */
    val moveSheet: StateFlow<MoveSheetUi?> = moving.sheet

    /** Opens Move to… for the selected links. */
    fun onMoveSelected() {
        val ids = uiState.value.selectedIds
        moving.start(uiState.value.groups.flatMap { it.links }.filter { it.id in ids })
    }

    fun onMovePick(categoryId: Long) = moving.pick(categoryId)

    fun onMoveDismiss() = moving.dismiss()

    fun onMoveCreateCategory(name: String, colorIndex: Int, colorArgb: Int?) {
        viewModelScope.launch { moving.create(name, colorIndex, colorArgb)?.let { _effects.send(LinksEffect.Message(it)) } }
    }

    fun onMoveConfirm() {
        viewModelScope.launch {
            val message = moving.confirm() ?: return@launch
            selection.value = emptySet()
            _effects.send(LinksEffect.Moved(message))
        }
    }

    fun onUndoMove() = moving.undo(viewModelScope)

    fun onDeleteSelected() {
        val ids = uiState.value.selectedIds
        if (ids.isEmpty()) return
        selection.value = emptySet()
        viewModelScope.launch {
            lastDeleted = deleteLinks(ids)
            val n = lastDeleted.size
            if (n > 0) _effects.send(LinksEffect.Deleted(if (n == 1) "Deleted 1 link" else "Deleted $n links"))
        }
    }

    fun onUndoDelete() {
        val links = lastDeleted
        lastDeleted = emptyList()
        viewModelScope.launch { restoreLinks(links) }
    }

    /** Switches how links are listed (cards, compact or plain) and remembers the choice. */
    fun onLayoutChosen(layout: LinkLayout) {
        viewModelScope.launch { setLinkLayout(layout) }
    }

    fun onOpen(item: LinkItemUi) {
        _effects.trySend(decideLinkOpening(item.url, settings.value.openLinksIn).toEffect())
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

    /** Pins exactly [ids] to the home screen, from the chooser sheet. */
    fun onPinnedChosen(ids: Set<Long>) {
        viewModelScope.launch { setPinnedCategories(ids) }
    }

    private fun chips(categories: List<Category>, selected: LinkFilter): List<FilterChipUi> {
        // A filter for a category that no longer exists falls back to All.
        val selectedId = (selected as? LinkFilter.InCategory)?.categoryId?.takeIf { id -> categories.any { it.id == id } }
        // Pinned categories, plus the one being filtered by even when it isn't pinned
        // (opened from the Categories tab), so the selection is always visible.
        val shown = categories.filter { it.pinned || it.id == selectedId }
        return listOf(FilterChipUi(null, "All", selectedId == null)) +
            shown.map { FilterChipUi(it.id, it.name, it.id == selectedId, it) }
    }
}
