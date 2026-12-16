package io.github.tanmayvaity.stash.feature.categories.presentation.detail

import io.github.tanmayvaity.stash.feature.links.presentation.move.MoveLinksSheet
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.items
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkLayoutMenu
import androidx.compose.runtime.remember
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryEditorSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.LargeScreenHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.copyText
import io.github.tanmayvaity.stash.core.presentation.platform.ExternalActions
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.feature.categories.presentation.CategoriesEffect
import io.github.tanmayvaity.stash.feature.categories.presentation.CategoriesViewModel
import io.github.tanmayvaity.stash.feature.categories.presentation.component.AddSiteRuleSheet
import io.github.tanmayvaity.stash.feature.categories.presentation.component.DeleteCategorySheet
import io.github.tanmayvaity.stash.feature.categories.presentation.component.SiteRuleRow
import io.github.tanmayvaity.stash.feature.categories.presentation.countLabel
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi
import io.github.tanmayvaity.stash.feature.links.presentation.LinksEffect
import io.github.tanmayvaity.stash.feature.links.presentation.component.CompactLinkRow
import io.github.tanmayvaity.stash.feature.links.presentation.component.PlainLinkRow
import io.github.tanmayvaity.stash.feature.links.presentation.component.PreviewLinkCard
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkCard
import io.github.tanmayvaity.stash.feature.links.presentation.component.SelectionBar
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import kotlinx.coroutines.launch

/** Everything the category screen can do, besides showing its links. */
data class CategoryLinksActions(
    val onBack: () -> Unit = {},
    val onEdit: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit = { _, _, _ -> },
    val onTogglePinned: () -> Unit = {},
    val onDelete: () -> Unit = {},
    val onAddRule: (String) -> Unit = {},
    val onDeleteRule: (Long) -> Unit = {},
    val onOpenLink: (LinkItemUi) -> Unit = {},
    val onCopyLink: (LinkItemUi) -> Unit = {},
    val onShareLink: (LinkItemUi) -> Unit = {},
    val onToggleSelected: (LinkItemUi) -> Unit = {},
    val onSelectAll: () -> Unit = {},
    val onClearSelection: () -> Unit = {},
    val onDeleteSelected: () -> Unit = {},
    val onMoveSelected: () -> Unit = {},
    val onLayoutChosen: (LinkLayout) -> Unit = {},
)

@Composable
fun CategoryLinksRoute(
    categoryId: Long,
    onBack: () -> Unit,
    onOpenInBrowser: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    categoriesViewModel: CategoriesViewModel = hiltViewModel(),
    viewModel: CategoryLinksViewModel = hiltViewModel<CategoryLinksViewModel, CategoryLinksViewModel.Factory>(
        creationCallback = { factory -> factory.create(categoryId) },
    ),
) {
    val categories by categoriesViewModel.uiState.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val snackbars = LocalSnackbarHostState.current

    LaunchedEffect(categoriesViewModel) {
        categoriesViewModel.effects.collect { effect ->
            when (effect) {
                is CategoriesEffect.Message -> launch { snackbars.showSnackbar(effect.text) }
                is CategoriesEffect.OpenCategory -> Unit
            }
        }
    }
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
                is LinksEffect.OpenInApp -> onOpenInBrowser(effect.url)
                is LinksEffect.ShareText -> ExternalActions.shareText(context, effect.text, effect.title)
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
                else -> Unit
            }
        }
    }

    val item = categories.categories.find { it.category.id == categoryId }
    // Loaded and gone: the category was just deleted, so leave its screen.
    var seen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(item == null, categories.categories.isNotEmpty()) {
        if (item != null) seen = true else if (seen) onBack()
    }
    if (item == null) return

    CategoryLinksScreen(
        item = item,
        rules = categories.rules.filter { it.category.id == categoryId },
        state = state,
        actions = CategoryLinksActions(
            onBack = onBack,
            onEdit = { name, color, argb -> categoriesViewModel.onRename(categoryId, name, color, argb) },
            onTogglePinned = { categoriesViewModel.onTogglePinned(categoryId) },
            onDelete = { categoriesViewModel.onDelete(categoryId) },
            onAddRule = { site -> categoriesViewModel.onAddRule(site, categoryId) },
            onDeleteRule = categoriesViewModel::onDeleteRule,
            onOpenLink = viewModel::onOpen,
            onCopyLink = viewModel::onCopy,
            onShareLink = viewModel::onShare,
            onToggleSelected = viewModel::onToggleSelected,
            onSelectAll = viewModel::onSelectAll,
            onClearSelection = viewModel::onClearSelection,
            onDeleteSelected = viewModel::onDeleteSelected,
            onMoveSelected = viewModel::onMoveSelected,
            onLayoutChosen = viewModel::onLayoutChosen,
        ),
        modifier = modifier,
        contentPadding = contentPadding,
    )
    val moveSheet by viewModel.moveSheet.collectAsStateWithLifecycle()
    moveSheet?.let { sheet ->
        MoveLinksSheet(
            sheet = sheet,
            categories = categories.plainCategories,
            onPick = viewModel::onMovePick,
            onCreateCategory = viewModel::onMoveCreateCategory,
            onMove = viewModel::onMoveConfirm,
            onDismiss = viewModel::onMoveDismiss,
        )
    }
}

/**
 * One category's own screen: its name and counts with edit, pin and delete in the top bar,
 * its site rules, and its links by date. Links work as on the home screen: tap to open,
 * long press to select several and delete them.
 */
@Composable
fun CategoryLinksScreen(
    item: CategoryWithCount,
    rules: List<SiteRule>,
    state: CategoryLinksUiState,
    actions: CategoryLinksActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    var addingRule by rememberSaveable { mutableStateOf(false) }
    val category = item.category
    // Unsorted can be pinned and browsed, but not edited, deleted or given site rules.
    val locked = category.isUnsorted
    val scheme = MaterialTheme.colorScheme
    BackHandler(enabled = state.selecting, onBack = actions.onClearSelection)

    Box(modifier.fillMaxSize().padding(contentPadding)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item(key = "header") {
                LargeScreenHeader(
                    title = category.name,
                    subtitle = if (locked) item.countLabel() else "${item.countLabel()} · ${if (rules.size == 1) "1 site rule" else "${rules.size} site rules"}",
                    onBack = actions.onBack,
                    actions = {
                        IconButton(onClick = actions.onTogglePinned) {
                            Icon(
                                StashIcons.Pin,
                                contentDescription = if (category.pinned) "Remove from home" else "Show on home",
                                tint = if (category.pinned) scheme.primary else scheme.onSurfaceVariant,
                            )
                        }
                        LinkLayoutMenu(current = state.layout, onChoose = actions.onLayoutChosen)
                        // Edit and delete are used less, so they sit in a menu and the bar stays
                        // roomy on small screens.
                        if (!locked) Box {
                            var more by remember { mutableStateOf(false) }
                            IconButton(onClick = { more = true }) {
                                Icon(StashIcons.More, contentDescription = "More options")
                            }
                            DropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                                DropdownMenuItem(
                                    text = { Text("Edit category") },
                                    leadingIcon = { Icon(StashIcons.Pen, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                    onClick = { more = false; editing = true },
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete category", color = scheme.error) },
                                    leadingIcon = {
                                        Icon(StashIcons.Trash, contentDescription = null, tint = scheme.error, modifier = Modifier.size(20.dp))
                                    },
                                    onClick = { more = false; deleting = true },
                                )
                            }
                        }
                    },
                )
            }
            if (locked) item(key = "locked") {
                Text(
                    "Links with no category land here. Unsorted can't be edited or deleted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp),
                )
            } else item(key = "rules") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionLabel(
                        "Site rules",
                        if (rules.isEmpty()) {
                            "Add a site to always save its links in ${category.name}, without auto-sorting."
                        } else {
                            "Links from these sites always land in ${category.name}, without auto-sorting."
                        },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        val count = rules.size + 1
                        rules.forEachIndexed { i, rule ->
                            SiteRuleRow(rule, shape = groupedShape(i, count), onRemove = { actions.onDeleteRule(rule.id) })
                        }
                        Surface(
                            onClick = { addingRule = true },
                            shape = groupedShape(count - 1, count),
                            color = scheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(StashIcons.Plus, contentDescription = null, modifier = Modifier.size(20.dp))
                                Text("Add a site rule", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            }
            if (state.layout == LinkLayout.Plain) {
                item(key = "plain-top") { Spacer(Modifier.height(16.dp)) }
                items(state.groups.flatMap { it.links }, key = { it.id }) { link ->
                    PlainLinkRow(
                        item = link,
                        onOpen = { actions.onOpenLink(link) },
                        selecting = state.selecting,
                        selected = link.id in state.selectedIds,
                        onLongClick = { actions.onToggleSelected(link) },
                        onToggleSelected = { actions.onToggleSelected(link) },
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 4.dp).animateItem(),
                    )
                }
            } else state.groups.forEach { group ->
                item(key = "group-${group.group}") {
                    Text(
                        group.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
                    )
                }
                itemsIndexed(group.links, key = { _, link -> link.id }) { index, link ->
                    val rowModifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 3.dp).animateItem()
                    if (state.layout == LinkLayout.Compact) {
                        CompactLinkRow(
                            item = link,
                            shape = groupedShape(index, group.links.size),
                            onOpen = { actions.onOpenLink(link) },
                            selecting = state.selecting,
                            selected = link.id in state.selectedIds,
                            onLongClick = { actions.onToggleSelected(link) },
                            onToggleSelected = { actions.onToggleSelected(link) },
                            modifier = rowModifier,
                        )
                    } else if (state.layout == LinkLayout.Previews) {
                        PreviewLinkCard(
                            item = link,
                            shape = groupedShape(index, group.links.size),
                            onOpen = { actions.onOpenLink(link) },
                            onCopy = { actions.onCopyLink(link) },
                            onShare = { actions.onShareLink(link) },
                            selecting = state.selecting,
                            selected = link.id in state.selectedIds,
                            onLongClick = { actions.onToggleSelected(link) },
                            onToggleSelected = { actions.onToggleSelected(link) },
                            modifier = rowModifier,
                        )
                    } else {
                        LinkCard(
                            item = link,
                            shape = groupedShape(index, group.links.size),
                            onOpen = { actions.onOpenLink(link) },
                            onCopy = { actions.onCopyLink(link) },
                            onShare = { actions.onShareLink(link) },
                            selecting = state.selecting,
                            selected = link.id in state.selectedIds,
                            onLongClick = { actions.onToggleSelected(link) },
                            onToggleSelected = { actions.onToggleSelected(link) },
                            modifier = rowModifier,
                        )
                    }
                }
            }
            if (state.isEmpty) {
                item(key = "empty") {
                    Text(
                        if (locked) "Nothing in Unsorted. Links that auto-sort can't place land here."
                        else "No links in ${category.name} yet. Links you save here, or that auto-sort picks for it, show up on this screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 40.dp),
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
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }

    if (editing && !locked) {
        CategoryEditorSheet(
            title = "Edit category",
            confirmLabel = "Save",
            initialName = category.name,
            initialColorIndex = category.colorIndex,
            initialColorArgb = category.colorArgb,
            iconKey = category.iconKey,
            onConfirm = { name, color, argb -> editing = false; actions.onEdit(name, color, argb) },
            onDismiss = { editing = false },
        )
    }
    if (deleting) {
        DeleteCategorySheet(
            name = category.name,
            linkCount = item.linkCount,
            onConfirm = { deleting = false; actions.onDelete() },
            onDismiss = { deleting = false },
        )
    }
    if (addingRule) {
        AddSiteRuleSheet(
            categories = listOf(category),
            initialCategoryId = category.id,
            onAdd = { site, _ -> addingRule = false; actions.onAddRule(site) },
            onDismiss = { addingRule = false },
        )
    }
}

@Composable
private fun SectionLabel(title: String, supporting: String) {
    Column(Modifier.padding(start = 8.dp, top = 4.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            supporting,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
