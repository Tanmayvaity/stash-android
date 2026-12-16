package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons

/**
 * Takes the search bar's place while links are being selected: close, how many are ticked,
 * select all, move to another category, and delete.
 */
@Composable
fun SelectionBar(
    count: Int,
    allSelected: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onMove: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(colors.secondaryContainer, RoundedCornerShape(28.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(StashIcons.Close, contentDescription = "Stop selecting", tint = colors.onSecondaryContainer)
        }
        // On narrow screens or with large text, "3 selected" becomes just "3" rather than
        // breaking across lines.
        BoxWithConstraints(Modifier.weight(1f).padding(start = 4.dp)) {
            val style = MaterialTheme.typography.titleMedium
            val full = "$count selected"
            val measurer = rememberTextMeasurer()
            val fits = remember(full, style, constraints.maxWidth) {
                measurer.measure(full, style, maxLines = 1, softWrap = false).size.width <= constraints.maxWidth
            }
            Text(
                if (fits) full else "$count",
                style = style,
                color = colors.onSecondaryContainer,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.semantics { contentDescription = full },
            )
        }
        TextButton(onClick = onSelectAll) {
            Text(
                if (allSelected) "Clear" else "Select all",
                color = colors.onSecondaryContainer,
                maxLines = 1,
                softWrap = false,
            )
        }
        IconButton(onClick = onMove) {
            Icon(StashIcons.MoveTo, contentDescription = "Move selected links", tint = colors.onSecondaryContainer)
        }
        IconButton(onClick = onDelete) {
            Icon(StashIcons.Trash, contentDescription = "Delete selected links", tint = colors.onSecondaryContainer)
        }
    }
}
