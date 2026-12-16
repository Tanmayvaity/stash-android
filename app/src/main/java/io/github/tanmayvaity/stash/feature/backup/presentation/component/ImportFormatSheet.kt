package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryPalette
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.FileExamples
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.MAX_IMPORT_BYTES

/** What Stash takes from each kind of file. */
internal val ImportFormat.whatIsRead: String
    get() = when (this) {
        ImportFormat.Json -> "A Stash backup. Brings back categories, tags, notes and dates."
        ImportFormat.Csv -> "Every web link in any column is saved. Title, description, category (or folder, collection, group, list) and tags (or labels) columns are used if present."
        ImportFormat.Html -> "Bookmarks exported from Chrome, Firefox or Safari. Folders match categories you already have."
        ImportFormat.Markdown -> "[title](link) and bare links. A ## heading sets the category; images are skipped."
        ImportFormat.PlainText -> "One web link per line."
    }

private val ImportFormat.hint: String
    get() = when (this) {
        ImportFormat.Json -> "A backup from Stash"
        ImportFormat.Csv -> "From Sheets, Excel or other apps"
        ImportFormat.Html -> "Browser bookmarks"
        ImportFormat.Markdown -> "Notes from Obsidian, Notion and others"
        ImportFormat.PlainText -> "A list of links"
    }

/**
 * Shown before the file picker: the kinds of file Stash reads, each with a sample and a line on
 * what is taken from it, then "Choose file". The picker still accepts every kind.
 */
@Composable
fun ImportFormatSheet(onChooseFile: () -> Unit, onDismiss: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(ImportFormat.Json) }
    StashActionSheet(
        title = "Import links",
        supportingText = "Stash reads these kinds of file. Tap one to see what it looks like.",
        onDismiss = onDismiss,
        confirmLabel = "Choose file",
        confirmIcon = StashIcons.Folder,
        onConfirm = onChooseFile,
    ) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val formats = ImportFormat.entries
            formats.forEachIndexed { i, format ->
                FormatRow(
                    label = format.label,
                    extension = format.extension,
                    hint = format.hint,
                    icon = format.export?.icon ?: StashIcons.Link,
                    palette = format.export?.palette ?: CategoryPalette.Neutral,
                    selected = format == selected,
                    onClick = { selected = format },
                    shape = groupedShape(i, formats.size),
                )
            }
        }
        AnimatedContent(selected, label = "import-example") { format ->
            Column(Modifier.padding(top = 16.dp)) {
                ExampleFile(title = "Example .${format.extension} file", text = FileExamples.of(format))
                Text(
                    format.whatIsRead,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                )
            }
        }
        Text(
            "Files up to ${MAX_IMPORT_BYTES / (1024 * 1024)} MB. Links you already have are skipped.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
        )
    }
}
