package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors

/** How many categories show before "Show all". */
const val COLLAPSED_CATEGORY_COUNT = 6

/** Categories whose name contains [query], ignoring case; all of them for a blank query. */
fun filterCategories(categories: List<Category>, query: String): List<Category> {
    val q = query.trim()
    return if (q.isEmpty()) categories else categories.filter { it.name.contains(q, ignoreCase = true) }
}

/**
 * The first [count] categories in their usual order, pinned ones first, always including
 * [selectedId] so the chosen category is visible while the list is collapsed.
 */
fun collapsedCategories(categories: List<Category>, selectedId: Long?, count: Int = COLLAPSED_CATEGORY_COUNT): List<Category> {
    val ordered = categories.sortedByDescending { it.pinned }
    val shown = ordered.take(count)
    val selected = ordered.find { it.id == selectedId }
    return if (selected == null || selected in shown) shown else shown.dropLast(1) + selected
}

/**
 * Category chips for picking where a link goes: a "New category" chip first so it's easy to
 * find, the first few categories, and "Show all" to expand. Expanded, a search field filters by
 * name. Used by the Save screen and the share sheet. [categories] includes Unsorted, which is
 * selected when [selectedId] is null.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryChooser(
    categories: List<Category>,
    selectedId: Long?,
    onPick: (Long) -> Unit,
    onNewCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val selected = selectedId ?: Category.UNSORTED_ID
    val collapsible = categories.size > COLLAPSED_CATEGORY_COUNT
    val shown = when {
        !collapsible -> categories
        expanded -> filterCategories(categories, query)
        else -> collapsedCategories(categories, selected)
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (collapsible && expanded) {
            CategorySearchField(query = query, onQueryChange = { query = it })
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StashFilterChip(
                label = "New category",
                selected = false,
                onClick = onNewCategory,
                leading = { Icon(StashIcons.Plus, contentDescription = null, modifier = Modifier.size(18.dp)) },
            )
            shown.forEach { category ->
                val palette = category.colors
                StashFilterChip(
                    label = category.name,
                    selected = category.id == selected,
                    onClick = { onPick(category.id) },
                    selectedContainer = palette.container,
                    selectedContent = palette.onContainer,
                    dot = palette.accent,
                )
            }
        }
        if (expanded && shown.isEmpty()) {
            Text(
                "No category called “${query.trim()}”",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        if (collapsible) {
            TextButton(onClick = { expanded = !expanded; if (!expanded) query = "" }) {
                Text(
                    if (expanded) "Show fewer" else "Show all ${categories.size}",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** Compact pill search field for filtering categories by name. */
@Composable
fun CategorySearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(colors.surfaceContainerHigh, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(StashIcons.Search, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text("Search categories", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Search categories" },
            )
        }
    }
}
