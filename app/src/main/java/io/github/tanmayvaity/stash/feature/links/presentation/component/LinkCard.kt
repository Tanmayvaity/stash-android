package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryTag
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.UNSORTED_LABEL
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi

/**
 * A saved link: badge, title, domain and time, category tag, and copy/share actions.
 * A long press starts selection mode; while [selecting], a tap ticks the link instead of
 * opening it and the badge shows a check mark when [selected].
 */
@Composable
fun LinkCard(
    item: LinkItemUi,
    shape: Shape,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    selected: Boolean = false,
    onLongClick: () -> Unit = {},
    onToggleSelected: () -> Unit = {},
) {
    val colors = item.category.colors
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = shape,
        color = if (selected) scheme.secondaryContainer else scheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .combinedClickable(
                    onClick = if (selecting) onToggleSelected else onOpen,
                    onLongClick = onLongClick,
                    onLongClickLabel = "Select",
                )
                .semantics { if (selecting) this.selected = selected }
                .padding(start = 14.dp, top = 14.dp, end = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ScallopBadge(
                spec = colors.shape,
                color = if (selected) scheme.primary else colors.container,
            ) {
                if (selected) {
                    Icon(StashIcons.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(22.dp))
                } else {
                    Text(
                        item.letter,
                        color = colors.onContainer,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${item.domain} · ${item.time}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryTag(
                        name = item.category?.name ?: UNSORTED_LABEL,
                        colors = colors,
                        autoSorted = item.autoSorted && item.category != null,
                    )
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                        if (!selecting) {
                            ActionIcon(StashIcons.Copy, "Copy link", onCopy)
                            ActionIcon(StashIcons.Share, "Share link", onShare)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.requiredSize(48.dp)) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}
