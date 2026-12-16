package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi

/**
 * The plainest way to list a link: a bullet and the full address, underlined like a link in a
 * document. Long addresses wrap under the text, not under the bullet. Tap opens, long press selects.
 */
@Composable
fun PlainLinkRow(
    item: LinkItemUi,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    selected: Boolean = false,
    onLongClick: () -> Unit = {},
    onToggleSelected: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) scheme.secondaryContainer else Color.Transparent,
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
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.width(16.dp).padding(top = 2.dp), contentAlignment = Alignment.TopCenter) {
                if (selected) {
                    Icon(StashIcons.Check, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(16.dp))
                } else {
                    Text("•", style = MaterialTheme.typography.bodyLarge, color = scheme.onSurface)
                }
            }
            Text(
                item.url,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
