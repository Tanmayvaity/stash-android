package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors

/** One row in the export or import sheet: a pastel badge, name, extension, hint and a radio mark. */
@Composable
internal fun FormatRow(
    label: String,
    extension: String,
    hint: String,
    icon: ImageVector,
    palette: CategoryColors,
    selected: Boolean,
    onClick: () -> Unit,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) colors.surfaceContainerHighest else colors.surfaceContainerHigh,
        label = "format-container",
    )
    val borderWidth by animateDpAsState(if (selected) 2.dp else 0.dp, label = "format-border")
    Surface(
        shape = shape,
        color = container,
        border = if (selected) BorderStroke(borderWidth, colors.onSurface) else null,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScallopBadge(spec = palette.shape, color = palette.container, size = 44.dp) {
                Icon(icon, contentDescription = null, tint = palette.onContainer, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(label, style = MaterialTheme.typography.titleMedium)
                    Text(".$extension", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
                Text(hint, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
            RadioMark(selected)
        }
    }
}

/** Round radio mark that fills and shows a check when selected. */
@Composable
private fun RadioMark(selected: Boolean) {
    val colors = MaterialTheme.colorScheme
    val fill by animateColorAsState(if (selected) colors.primary else Color.Transparent, label = "radio-fill")
    Box(
        Modifier
            .size(24.dp)
            .border(2.dp, if (selected) colors.primary else colors.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Surface(shape = CircleShape, color = fill, modifier = Modifier.size(24.dp)) {}
        AnimatedVisibility(visible = selected, enter = scaleIn(), exit = scaleOut()) {
            Icon(StashIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * A sample file in a monospace block. Long lines scroll sideways instead of wrapping, and tall
 * samples scroll inside the block so the sheet's buttons stay in view.
 */
@Composable
internal fun ExampleFile(title: String, text: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceContainerHighest,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                Modifier
                    .heightIn(max = 168.dp)
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp)
                    .semantics { contentDescription = title },
            ) {
                Text(
                    text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = colors.onSurface,
                    softWrap = false,
                )
            }
        }
    }
}
