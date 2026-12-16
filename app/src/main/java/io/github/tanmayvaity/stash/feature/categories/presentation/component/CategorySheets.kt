package io.github.tanmayvaity.stash.feature.categories.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.domain.model.Category

/** Bottom sheet that asks for a site and the category its links should always go to. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSiteRuleSheet(
    categories: List<Category>,
    onAdd: (site: String, categoryId: Long) -> Unit,
    onDismiss: () -> Unit,
    initialCategoryId: Long? = null,
) {
    var site by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf(initialCategoryId) }
    val focus = remember { FocusRequester() }
    StashActionSheet(
        title = "Add a site rule",
        supportingText = "Links from this site skip auto-sorting and always go to one category.",
        onDismiss = onDismiss,
        confirmLabel = "Add rule",
        onConfirm = { categoryId?.let { onAdd(site, it) } },
        confirmEnabled = site.isNotBlank() && categoryId != null,
    ) {
        OutlinedTextField(
            value = site,
            onValueChange = { site = it },
            label = { Text("Site") },
            placeholder = { Text("youtube.com") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        LaunchedEffect(Unit) { focus.requestFocus() }
        Text("Always save its links to", style = MaterialTheme.typography.titleSmall)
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
}

/** Bottom sheet that confirms deleting a category. */
@Composable
fun DeleteCategorySheet(name: String, linkCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    StashActionSheet(
        title = "Delete $name?",
        supportingText = if (linkCount == 0) {
            "Its site rules are removed too."
        } else {
            "Its ${if (linkCount == 1) "link moves" else "$linkCount links move"} to Unsorted and its site rules are removed."
        },
        onDismiss = onDismiss,
        confirmLabel = "Delete",
        onConfirm = onConfirm,
        destructive = true,
    )
}
