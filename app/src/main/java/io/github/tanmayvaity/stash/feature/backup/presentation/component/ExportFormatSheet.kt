package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryPalette
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.FileExamples

private val ExportFormat.hint: String
    get() = when (this) {
        ExportFormat.Json -> "Full backup with categories and tags"
        ExportFormat.Csv -> "Opens in Sheets or Excel"
        ExportFormat.Html -> "Import into Chrome, Firefox or Safari"
        ExportFormat.Markdown -> "For notes apps like Obsidian or Notion"
    }

internal val ExportFormat.icon: ImageVector
    get() = when (this) {
        ExportFormat.Json -> StashIcons.Braces
        ExportFormat.Csv -> StashIcons.Table
        ExportFormat.Html -> StashIcons.Globe
        ExportFormat.Markdown -> StashIcons.MarkdownFile
    }

internal val ExportFormat.palette: CategoryColors
    get() = when (this) {
        ExportFormat.Json -> CategoryPalette.Blue
        ExportFormat.Csv -> CategoryPalette.Green
        ExportFormat.Html -> CategoryPalette.Orange
        ExportFormat.Markdown -> CategoryPalette.Purple
    }

/**
 * Bottom sheet that picks the export format: a grouped list of formats, each with a scalloped
 * pastel icon badge and a radio mark, a sample of the chosen file, then an Export button. JSON is
 * picked to start with.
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
                    label = format.label,
                    extension = format.extension,
                    hint = format.hint,
                    icon = format.icon,
                    palette = format.palette,
                    selected = format == selected,
                    onClick = { selected = format },
                    shape = groupedShape(i, formats.size),
                )
            }
        }
        AnimatedContent(selected, label = "export-example") { format ->
            ExampleFile(
                title = "Example .${format.extension} file",
                text = FileExamples.of(format),
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
