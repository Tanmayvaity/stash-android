package io.github.tanmayvaity.stash.feature.links.presentation.move

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryChooser
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryEditorSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons

/** Nothing picked: matches no category, so no chip is selected. */
private const val NONE_PICKED = Long.MIN_VALUE

/**
 * Picks a category for one or more links: the same chooser as the Save screen (search, show all,
 * New category), with the links' current category picked when they share one.
 */
@Composable
fun MoveLinksSheet(
    sheet: MoveSheetUi,
    categories: List<Category>,
    onPick: (Long) -> Unit,
    onCreateCategory: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit,
    onMove: () -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    StashActionSheet(
        title = sheet.title,
        supportingText = if (sheet.currentId == null) "These links are in different categories." else null,
        confirmLabel = "Move",
        confirmIcon = StashIcons.MoveTo,
        confirmEnabled = sheet.canMove,
        onConfirm = onMove,
        onDismiss = onDismiss,
    ) {
        CategoryChooser(
            categories = categories,
            // The chooser reads null as Unsorted, so "nothing picked" needs an id of its own.
            selectedId = sheet.pickedId ?: NONE_PICKED,
            onPick = onPick,
            onNewCategory = { creating = true },
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
    if (creating) {
        CategoryEditorSheet(
            title = "New category",
            confirmLabel = "Create",
            initialColorIndex = categories.count { !it.isUnsorted },
            onConfirm = { name, color, argb -> creating = false; onCreateCategory(name, color, argb) },
            onDismiss = { creating = false },
        )
    }
}
