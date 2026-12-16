package io.github.tanmayvaity.stash.feature.links.presentation

import io.github.tanmayvaity.stash.feature.links.presentation.move.MoveLinksSheet
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.tanmayvaity.stash.feature.links.presentation.component.PinnedCategoriesSheet
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import io.github.tanmayvaity.stash.feature.links.presentation.component.CompactLinkRow
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkLayoutMenu
import io.github.tanmayvaity.stash.feature.links.presentation.component.PlainLinkRow
import io.github.tanmayvaity.stash.feature.links.presentation.component.PreviewLinkCard
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import io.github.tanmayvaity.stash.core.presentation.platform.ExternalActions
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.copyText
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareLinkSheet
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareTarget
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import io.github.tanmayvaity.stash.feature.links.presentation.component.SelectionBar
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashExtendedFab
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkCard
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinksSearchBar

/** Callbacks from the links screen: navigation plus per-link actions. */
data class LinksActions(
    val onSaveLink: () -> Unit = {},
    val onOpenLink: (LinkItemUi) -> Unit = {},
    val onCopyLink: (LinkItemUi) -> Unit = {},
    val onShareLink: (LinkItemUi) -> Unit = {},
    val onShareTarget: (LinkItemUi, ShareTarget) -> Unit = { _, _ -> },
    val onDismissShare: () -> Unit = {},
    val onLongPress: (LinkItemUi) -> Unit = {},
    val onToggleSelected: (LinkItemUi) -> Unit = {},
    val onSelectAll: () -> Unit = {},
    val onClearSelection: () -> Unit = {},
    val onDeleteSelected: () -> Unit = {},
    val onMoveSelected: () -> Unit = {},
    val onLayoutChosen: (LinkLayout) -> Unit = {},
    val onPinnedChosen: (Set<Long>) -> Unit = {},
)

/** Navigation callbacks the app shell provides. */
data class LinksNavigation(
    val onSaveLink: () -> Unit = {},
    val onSaveUrl: (String) -> Unit = {},
    val onOpenInBrowser: (String) -> Unit = {},
)

@Composable
fun LinksRoute(
    navigation: LinksNavigation,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: LinksViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val snackbars = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LinksEffect.CopyToClipboard -> {
                    clipboard.copyText(effect.text)
                    launch { snackbars.showSnackbar(effect.message) }
                }
                is LinksEffect.OpenUrl -> if (!ExternalActions.openUrl(context, effect.url)) {
                    launch { snackbars.showSnackbar("No app can open this link") }
                }
                is LinksEffect.OpenInApp -> navigation.onOpenInBrowser(effect.url)
                is LinksEffect.SendMessage -> if (!ExternalActions.sendAsMessage(context, effect.text)) {
                    launch { snackbars.showSnackbar("No messaging app found") }
                }
                is LinksEffect.ShareText -> ExternalActions.shareText(context, effect.text, effect.title)
                is LinksEffect.OfferClipboardLink -> launch {
                    val result = snackbars.showSnackbar(
                        message = "Save the link you copied?",
                        actionLabel = "Save",
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) navigation.onSaveUrl(effect.url)
                }
                is LinksEffect.Deleted -> launch {
                    snackbars.currentSnackbarData?.dismiss()
                    val result = snackbars.showSnackbar(effect.message, actionLabel = "Undo", duration = SnackbarDuration.Long)
                    if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete()
                }
                is LinksEffect.Moved -> launch {
                    snackbars.currentSnackbarData?.dismiss()
                    val result = snackbars.showSnackbar(effect.message, actionLabel = "Undo", duration = SnackbarDuration.Long)
                    if (result == SnackbarResult.ActionPerformed) viewModel.onUndoMove()
                }
                is LinksEffect.Message -> launch { snackbars.showSnackbar(effect.text) }
            }
        }
    }

    // Offer to save a copied link whenever the screen comes back to the foreground.
    LifecycleResumeEffect(viewModel) {
        val job = scope.launch {
            val text = clipboard.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
            viewModel.onClipboardText(text)
        }
        onPauseOrDispose { job.cancel() }
    }

    LinksScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        actions = LinksActions(
            onSaveLink = navigation.onSaveLink,
            onOpenLink = viewModel::onOpen,
            onCopyLink = viewModel::onCopy,
            onShareLink = viewModel::onShare,
            onShareTarget = viewModel::onShareTarget,
            onDismissShare = viewModel::onDismissShare,
            onLongPress = viewModel::onLongPress,
            onToggleSelected = viewModel::onToggleSelected,
            onSelectAll = viewModel::onSelectAll,
            onClearSelection = viewModel::onClearSelection,
            onDeleteSelected = viewModel::onDeleteSelected,
            onMoveSelected = viewModel::onMoveSelected,
            onLayoutChosen = viewModel::onLayoutChosen,
            onPinnedChosen = viewModel::onPinnedChosen,
        ),
        contentPadding = contentPadding,
        modifier = modifier,
    )
    val moveSheet by viewModel.moveSheet.collectAsStateWithLifecycle()
    moveSheet?.let { sheet ->
        MoveLinksSheet(
            sheet = sheet,
            categories = state.categories,
            onPick = viewModel::onMovePick,
            onCreateCategory = viewModel::onMoveCreateCategory,
            onMove = viewModel::onMoveConfirm,
            onDismiss = viewModel::onMoveDismiss,
        )
    }
}

@Composable
fun LinksScreen(
    state: LinksUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (Long?) -> Unit,
    actions: LinksActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(enabled = state.selecting, onBack = actions.onClearSelection)
    var choosingPinned by rememberSaveable { mutableStateOf(false) }
    if (choosingPinned) {
        PinnedCategoriesSheet(
            categories = state.categories,
            onDone = { ids ->
                choosingPinned = false
                actions.onPinnedChosen(ids)
            },
            onDismiss = { choosingPinned = false },
        )
    }
    Box(modifier.fillMaxSize().padding(contentPadding)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item(key = "header") {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    // Keeps its place while selecting; the selection bar floats over it.
                    LinksSearchBar(
                        query = state.query,
                        onQueryChange = onQueryChange,
                        modifier = Modifier.alpha(if (state.selecting) 0f else 1f),
                    )
                    Row(
                        Modifier.padding(start = 4.dp, top = 20.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Your links", style = MaterialTheme.typography.displaySmall)
                            Text(
                                state.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        LinkLayoutMenu(current = state.layout, onChoose = actions.onLayoutChosen)
                    }
                }
            }
            item(key = "chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                ) {
                    items(state.chips, key = { chip -> chip.categoryId?.let { "category-$it" } ?: "all" }) { chip ->
                        StashFilterChip(
                            label = chip.label,
                            selected = chip.selected,
                            onClick = { onFilterSelected(chip.categoryId) },
                            dot = chip.category?.let { it.colors.accent },
                        )
                    }
                    item(key = "choose") {
                        FilledTonalIconButton(onClick = { choosingPinned = true }) {
                            Icon(StashIcons.Pen, contentDescription = "Choose categories on home", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            if (state.layout == LinkLayout.Plain) {
                item(key = "plain-top") { Spacer(Modifier.height(4.dp)) }
                items(state.groups.flatMap { it.links }, key = { it.id }) { link ->
                    PlainLinkRow(
                        item = link,
                        onOpen = { actions.onOpenLink(link) },
                        selecting = state.selecting,
                        selected = link.id in state.selectedIds,
                        onLongClick = { actions.onLongPress(link) },
                        onToggleSelected = { actions.onToggleSelected(link) },
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp).animateItem(),
                    )
                }
            } else state.groups.forEach { group ->
                item(key = "group-${group.group}") {
                    Text(
                        group.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 8.dp),
                    )
                }
                itemsIndexed(group.links, key = { _, link -> link.id }) { index, link ->
                    if (state.layout == LinkLayout.Compact) {
                        CompactLinkRow(
                            item = link,
                            shape = groupedShape(index, group.links.size),
                            onOpen = { actions.onOpenLink(link) },
                            selecting = state.selecting,
                            selected = link.id in state.selectedIds,
                            onLongClick = { actions.onLongPress(link) },
                            onToggleSelected = { actions.onToggleSelected(link) },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 2.dp)
                                .animateItem(),
                        )
                        return@itemsIndexed
                    }
                    if (state.layout == LinkLayout.Previews) {
                        PreviewLinkCard(
                            item = link,
                            shape = groupedShape(index, group.links.size),
                            onOpen = { actions.onOpenLink(link) },
                            onCopy = { actions.onCopyLink(link) },
                            onShare = { actions.onShareLink(link) },
                            selecting = state.selecting,
                            selected = link.id in state.selectedIds,
                            onLongClick = { actions.onLongPress(link) },
                            onToggleSelected = { actions.onToggleSelected(link) },
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 3.dp)
                                .animateItem(),
                        )
                        return@itemsIndexed
                    }
                    LinkCard(
                        item = link,
                        shape = groupedShape(index, group.links.size),
                        onOpen = { actions.onOpenLink(link) },
                        onCopy = { actions.onCopyLink(link) },
                        onShare = { actions.onShareLink(link) },
                        selecting = state.selecting,
                        selected = link.id in state.selectedIds,
                        onLongClick = { actions.onLongPress(link) },
                        onToggleSelected = { actions.onToggleSelected(link) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 3.dp)
                            .animateItem(),
                    )
                }
            }
            if (state.isEmpty) {
                item(key = "empty") {
                    Text(
                        text = if (state.totalLinks == 0) {
                            "No links yet. Tap Save link, or share a link to Stash from any app."
                        } else {
                            "Nothing matches that. Try another search or category."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 48.dp),
                    )
                }
            }
        }
        if (state.selecting) {
            SelectionBar(
                count = state.selectedIds.size,
                allSelected = state.allSelected,
                onClose = actions.onClearSelection,
                onSelectAll = actions.onSelectAll,
                onDelete = actions.onDeleteSelected,
                onMove = actions.onMoveSelected,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        } else {
            StashExtendedFab(
                text = "Save link",
                icon = StashIcons.Plus,
                onClick = actions.onSaveLink,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            )
        }
    }
    state.sharing?.let { item ->
        ShareLinkSheet(
            item = item,
            onTarget = { target -> actions.onShareTarget(item, target) },
            onDismiss = actions.onDismissShare,
        )
    }
}
