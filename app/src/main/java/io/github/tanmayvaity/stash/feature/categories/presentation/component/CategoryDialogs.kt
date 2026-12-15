package io.github.tanmayvaity.stash.feature.categories.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.model.Category

/** Asks for a site and the category its links should always go to. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSiteRuleDialog(
    categories: List<Category>,
    onAdd: (site: String, categoryId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var site by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a site rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = site,
                    onValueChange = { site = it },
                    label = { Text("Site") },
                    placeholder = { Text("youtube.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                )
                Text("Always save its links to", style = MaterialTheme.typography.bodyMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        val palette = category.colors
                        StashFilterChip(
                            label = category.name,
                            selected = category.id == categoryId,
                            onClick = { categoryId = category.id },
                            selectedContainer = palette.container,
                            selectedContent = palette.onContainer,
                            dot = palette.accent,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { categoryId?.let { onAdd(site, it) } },
                enabled = site.isNotBlank() && categoryId != null,
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun DeleteCategoryDialog(name: String, linkCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete $name?") },
        text = {
            Text(
                if (linkCount == 0) {
                    "Its site rules are removed too."
                } else {
                    "Its ${if (linkCount == 1) "link moves" else "$linkCount links move"} to Unsorted and its site rules are removed."
                },
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Delete", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
