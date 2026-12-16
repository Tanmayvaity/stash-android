package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat

private val ExportFormat.hint: String
    get() = when (this) {
        ExportFormat.Json -> "Full backup with categories and tags. Import it back into Stash."
        ExportFormat.Csv -> "Opens in Sheets or Excel."
        ExportFormat.Html -> "Import into Chrome, Firefox or Safari bookmarks."
    }

/** Bottom sheet that picks the export format. Picking a row closes the sheet. */
@Composable
fun ExportFormatSheet(onPick: (ExportFormat) -> Unit, onDismiss: () -> Unit) {
    StashActionSheet(title = "Export links as", onDismiss = onDismiss) { hideThen ->
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val formats = ExportFormat.entries
            formats.forEachIndexed { i, format ->
                Surface(
                    onClick = { hideThen { onPick(format) } },
                    shape = groupedShape(i, formats.size),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text(format.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            format.hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
