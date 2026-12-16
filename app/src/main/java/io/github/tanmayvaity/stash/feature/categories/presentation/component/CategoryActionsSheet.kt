package io.github.tanmayvaity.stash.feature.categories.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SheetHandle
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.CategoryIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.feature.categories.presentation.countLabel
import kotlinx.coroutines.launch

/**
 * Actions for one category: a header with its scalloped badge, name and counts, a grouped
 * list of actions with icons, and Delete set apart in the error colours. The sheet animates
 * away before an action runs.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CategoryActionsSheet(
    item: CategoryWithCount,
    ruleCount: Int,
    onShowLinks: () -> Unit,
    onRename: () -> Unit,
    onAddRule: () -> Unit,
    onTogglePinned: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val hideThen: (() -> Unit) -> Unit = { action ->
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }
    val colors = MaterialTheme.colorScheme
    val palette = item.category.colors
    // Unsorted can only be opened and pinned: no edit, site rules or delete.
    val locked = item.category.isUnsorted
    val rows = if (locked) 2 else 4

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetHandle() },
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Row(
                Modifier.padding(start = 8.dp, end = 8.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ScallopBadge(spec = palette.shape, color = palette.accent, size = 56.dp) {
                    Icon(
                        CategoryIcons.forKey(item.category.iconKey),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column {
                    Text(
                        item.category.name,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (locked) "${item.countLabel()} · Links with no category" else "${item.countLabel()} · ${if (ruleCount == 1) "1 site rule" else "$ruleCount site rules"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                ActionRow(
                    icon = StashIcons.ArrowForward,
                    title = "Show links",
                    subtitle = if (locked) "Its links" else "Its links and site rules",
                    shape = groupedShape(0, rows),
                    badgeColor = palette.container,
                    badgeContent = palette.onContainer,
                    trailing = item.countLabel(),
                    onClick = { hideThen(onShowLinks) },
                )
                if (!locked) ActionRow(
                    icon = StashIcons.Pen,
                    title = "Edit",
                    subtitle = "Change its name or colour",
                    shape = groupedShape(1, 4),
                    onClick = { hideThen(onRename) },
                )
                if (!locked) ActionRow(
                    icon = StashIcons.Globe,
                    title = "Add a site rule",
                    subtitle = "Always save a site's links here",
                    shape = groupedShape(2, 4),
                    onClick = { hideThen(onAddRule) },
                )
                val pinned = item.category.pinned
                ActionRow(
                    icon = StashIcons.Pin,
                    title = if (pinned) "Remove from home" else "Show on home",
                    subtitle = if (pinned) "Its filter leaves the home screen" else "Add its filter above your links",
                    shape = groupedShape(rows - 1, rows),
                    showChevron = false,
                    onClick = { hideThen(onTogglePinned) },
                )
            }

            if (locked) {
                Text(
                    "Unsorted can't be edited or deleted. Links land here when they have no category.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 16.dp),
                )
            } else ActionRow(
                icon = StashIcons.Trash,
                title = "Delete category",
                subtitle = if (item.linkCount == 0) "It has no links" else "Its links move to Unsorted",
                shape = RoundedCornerShape(24.dp),
                container = colors.errorContainer,
                badgeColor = colors.error,
                badgeContent = colors.onError,
                titleColor = colors.onErrorContainer,
                showChevron = false,
                onClick = { hideThen(onDelete) },
                modifier = Modifier.padding(top = 16.dp),
            )

            TextButton(
                onClick = { hideThen(onDismiss) },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(min = 48.dp),
            ) { Text("Cancel", style = MaterialTheme.typography.titleSmall) }
        }
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    badgeColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    badgeContent: Color = MaterialTheme.colorScheme.onSurface,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    trailing: String? = null,
    showChevron: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = shape, color = container, modifier = modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier.size(40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(shape = CircleShape, color = badgeColor, contentColor = badgeContent, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (titleColor == colors.onSurface) colors.onSurfaceVariant else titleColor.copy(alpha = 0.8f),
                )
            }
            if (trailing != null) {
                Text(trailing, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            }
            if (showChevron) {
                Icon(StashIcons.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }
    }
}
