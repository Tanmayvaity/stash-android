package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.CategoryIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape

/**
 * Chooser for which categories show as filters on the home screen: every category with a
 * check box, ticked when pinned. Done saves the choice; every category stays on the
 * Categories tab whatever is picked here.
 */
@Composable
fun PinnedCategoriesSheet(
    categories: List<Category>,
    onDone: (Set<Long>) -> Unit,
    onDismiss: () -> Unit,
) {
    var chosen by rememberSaveable { mutableStateOf(categories.filter { it.pinned }.map { it.id }.toLongArray()) }
    val chosenSet = chosen.toSet()
    StashActionSheet(
        title = "Categories on home",
        supportingText = "Pick the ones to show as filters above your links. All of them stay on the Categories tab.",
        onDismiss = onDismiss,
        confirmLabel = if (chosenSet.size == 1) "Show 1 category" else "Show ${chosenSet.size} categories",
        confirmIcon = StashIcons.Check,
        onConfirm = { onDone(chosenSet) },
    ) {
        if (categories.isEmpty()) {
            Text(
                "No categories yet. Add one on the Categories tab.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            categories.forEachIndexed { i, category ->
                val on = category.id in chosenSet
                ChooserRow(
                    category = category,
                    checked = on,
                    onCheckedChange = { checked ->
                        chosen = (if (checked) chosenSet + category.id else chosenSet - category.id).toLongArray()
                    },
                    index = i,
                    count = categories.size,
                )
            }
        }
    }
}

@Composable
private fun ChooserRow(category: Category, checked: Boolean, onCheckedChange: (Boolean) -> Unit, index: Int, count: Int) {
    val palette = category.colors
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = groupedShape(index, count),
        color = if (checked) scheme.surfaceContainerHighest else scheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Checkbox),
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ScallopBadge(spec = palette.shape, color = palette.accent, size = 40.dp) {
                Icon(CategoryIcons.forKey(category.iconKey), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Text(
                category.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // The whole row toggles; the box only shows the state.
            Checkbox(checked = checked, onCheckedChange = null, modifier = Modifier.padding(12.dp))
        }
    }
}
