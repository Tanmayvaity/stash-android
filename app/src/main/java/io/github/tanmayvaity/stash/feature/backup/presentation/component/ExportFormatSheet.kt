package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryPalette
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat

private val ExportFormat.hint: String
    get() = when (this) {
        ExportFormat.Json -> "Full backup with categories and tags"
        ExportFormat.Csv -> "Opens in Sheets or Excel"
        ExportFormat.Html -> "Import into Chrome, Firefox or Safari"
        ExportFormat.Markdown -> "For notes apps like Obsidian or Notion"
    }

private val ExportFormat.icon: ImageVector
    get() = when (this) {
        ExportFormat.Json -> StashIcons.Braces
        ExportFormat.Csv -> StashIcons.Table
        ExportFormat.Html -> StashIcons.Globe
        ExportFormat.Markdown -> StashIcons.MarkdownFile
    }

private val ExportFormat.palette: CategoryColors
    get() = when (this) {
        ExportFormat.Json -> CategoryPalette.Blue
        ExportFormat.Csv -> CategoryPalette.Green
        ExportFormat.Html -> CategoryPalette.Orange
        ExportFormat.Markdown -> CategoryPalette.Purple
    }

/**
 * Bottom sheet that picks the export format: a grouped list of formats, each with a scalloped
 * pastel icon badge and a radio mark, then an Export button. JSON is picked to start with.
 */
@Composable
fun ExportFormatSheet(linkCount: Int, onPick: (ExportFormat) -> Unit, onDismiss: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(ExportFormat.Json) }
    StashActionSheet(
        title = "Export links",
        supportingText = "${if (linkCount == 1) "1 link" else "$linkCount links"} · saved to a file you choose",
        onDismiss = onDismiss,
        confirmLabel = "Export as ${selected.extension.uppercase()}",
        confirmIcon = StashIcons.Download,
        onConfirm = { onPick(selected) },
    ) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val formats = ExportFormat.entries
            formats.forEachIndexed { i, format ->
                FormatRow(
                    format = format,
                    selected = format == selected,
                    onClick = { selected = format },
                    shape = groupedShape(i, formats.size),
                )
            }
        }
    }
}

@Composable
private fun FormatRow(
    format: ExportFormat,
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
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val palette = format.palette
            ScallopBadge(spec = palette.shape, color = palette.container, size = 48.dp) {
                Icon(format.icon, contentDescription = null, tint = palette.onContainer, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(format.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        ".${format.extension}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(format.hint, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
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
