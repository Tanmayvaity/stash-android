package io.github.tanmayvaity.stash.feature.categories.presentation.detail

import io.github.tanmayvaity.stash.feature.links.presentation.move.MoveSheetUi
import io.github.tanmayvaity.stash.feature.links.presentation.move.LinkMoving
import io.github.tanmayvaity.stash.feature.links.presentation.toEffect
import io.github.tanmayvaity.stash.feature.browser.domain.usecase.DecideLinkOpeningUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FormatLinkTextUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.RestoreLinksUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.LinkGroupUi
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi
import io.github.tanmayvaity.stash.feature.links.presentation.LinksEffect
import io.github.tanmayvaity.stash.feature.links.presentation.timeLabel
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.SetLinkLayoutUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock

data class CategoryLinksUiState(
    val groups: List<LinkGroupUi> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val layout: LinkLayout = LinkLayout.Cards,
    val isLoading: Boolean = true,
) {
    val selecting: Boolean get() = selectedIds.isNotEmpty()
    val visibleIds: Set<Long> get() = groups.flatMapTo(mutableSetOf()) { g -> g.links.map { it.id } }
    val allSelected: Boolean get() = selecting && selectedIds.containsAll(visibleIds)
    val isEmpty: Boolean get() = !isLoading && groups.isEmpty()
}

/**
 * The links in one category, for its own screen: open, copy and share them, or select several
 * with a long press and delete them (with Undo). The category's own actions (edit, pin, site
 * rules, delete) come from [io.github.tanmayvaity.stash.feature.categories.presentation.CategoriesViewModel].
 */
@HiltViewModel(assistedFactory = CategoryLinksViewModel.Factory::class)
class CategoryLinksViewModel @AssistedInject constructor(
    @Assisted categoryId: Long,
    observeLinkGroups: ObserveLinkGroupsUseCase,
    settingsRepository: SettingsRepository,
    private val formatLinkText: FormatLinkTextUseCase,
    private val deleteLinks: DeleteLinksUseCase,
    private val restoreLinks: RestoreLinksUseCase,
    private val clock: Clock,
    private val setLinkLayout: SetLinkLayoutUseCase,
    private val decideLinkOpening: DecideLinkOpeningUseCase,
    private val moving: LinkMoving,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(categoryId: Long): CategoryLinksViewModel
    }

    private val selection = MutableStateFlow<Set<Long>>(emptySet())
    private var lastDeleted: List<Link> = emptyList()

    private val settings = settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    private val _effects = Channel<LinksEffect>(Channel.BUFFERED)
    val effects: Flow<LinksEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<CategoryLinksUiState> = combine(
        observeLinkGroups(flowOf(LinkFilter.InCategory(categoryId)), flowOf("")),
        settings,
        selection,
    ) { groups, s, selected ->
        val ui = groups.map { g ->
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
                        imageUrl = link.imageUrl.takeIf { s.fetchPreviews },
                    )
                },
            )
        }
        val state = CategoryLinksUiState(groups = ui, layout = s.linkLayout, isLoading = false)
        state.copy(selectedIds = selected intersect state.visibleIds)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryLinksUiState())

    fun onOpen(item: LinkItemUi) {
        _effects.trySend(decideLinkOpening(item.url, settings.value.openLinksIn).toEffect())
    }

    fun onCopy(item: LinkItemUi) {
        _effects.trySend(LinksEffect.CopyToClipboard(format(item, settings.value.copyFormat), "Link copied"))
    }

    fun onShare(item: LinkItemUi) {
        _effects.trySend(LinksEffect.ShareText(format(item, CopyFormat.TitleAndUrl), item.title))
    }

    fun onToggleSelected(item: LinkItemUi) {
        selection.value = uiState.value.selectedIds.let { if (item.id in it) it - item.id else it + item.id }
    }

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

    private fun format(item: LinkItemUi, format: CopyFormat) =
        formatLinkText(item.title, item.url, format, item.category?.name, settings.value.includeCategory)

    /** Same remembered choice as the home list, so both screens show links the same way. */
    fun onLayoutChosen(layout: LinkLayout) {
        viewModelScope.launch { setLinkLayout(layout) }
    }
}
