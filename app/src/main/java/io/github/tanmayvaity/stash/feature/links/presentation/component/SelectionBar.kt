package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
 * select all, and delete.
 */
@Composable
fun SelectionBar(
    count: Int,
    allSelected: Boolean,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(colors.secondaryContainer, RoundedCornerShape(28.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(StashIcons.Close, contentDescription = "Stop selecting", tint = colors.onSecondaryContainer)
        }
        Text(
            "$count selected",
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSecondaryContainer,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        TextButton(onClick = onSelectAll) {
            Text(if (allSelected) "Clear" else "Select all", color = colors.onSecondaryContainer)
        }
        IconButton(onClick = onDelete) {
            Icon(StashIcons.Trash, contentDescription = "Delete selected links", tint = colors.onSecondaryContainer)
        }
    }
}
