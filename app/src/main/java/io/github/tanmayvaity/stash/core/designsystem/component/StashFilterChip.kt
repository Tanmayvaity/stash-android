package io.github.tanmayvaity.stash.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.icon.StashIcons

/**
 * Filter chip from the mockup: 36dp tall, 10dp corners, outlined when off and filled with a
 * check mark when on. Pass [selectedContainer]/[selectedContent] for category-coloured chips,
 * and [dot] to show a colour dot while unselected.
 */
@Composable
fun StashFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainer: Color = MaterialTheme.colorScheme.primary,
    selectedContent: Color = MaterialTheme.colorScheme.onPrimary,
    dot: Color? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) selectedContainer else Color.Transparent,
        contentColor = if (selected) selectedContent else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) selectedContainer else colors.outline),
    ) {
        val start = if (selected || dot != null || leading != null) 8.dp else 14.dp
        Row(
            modifier = Modifier.padding(PaddingValues(start = start, end = 14.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            when {
                selected -> Icon(StashIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                leading != null -> leading()
                dot != null -> Box(
                    Modifier
                        .padding(start = 4.dp)
                        .size(8.dp)
                        .background(dot, CircleShape),
                )
            }
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}
