package io.github.tanmayvaity.stash.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.icon.CategoryIcons
import io.github.tanmayvaity.stash.core.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.designsystem.theme.CategoryPalette

/**
 * Bottom sheet that creates or edits a category: a live preview tile, a name field, and a row
 * of palette colour swatches. Used by Save and by the Categories screen.
 *
 * @param initialColorIndex the colour picked when the sheet opens; for a new category pass the
 *   next palette colour, the one Stash would have chosen on its own
 */
@Composable
fun CategoryEditorSheet(
    title: String,
    confirmLabel: String,
    initialColorIndex: Int,
    onConfirm: (name: String, colorIndex: Int) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    iconKey: String = "folder",
) {
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialName, TextRange(initialName.length)))
    }
    var colorIndex by rememberSaveable { mutableIntStateOf(Math.floorMod(initialColorIndex, CategoryPalette.all.size)) }
    val focus = remember { FocusRequester() }

    StashActionSheet(
        title = title,
        onDismiss = onDismiss,
        confirmLabel = confirmLabel,
        onConfirm = { onConfirm(name.text, colorIndex) },
        confirmEnabled = name.text.isNotBlank(),
    ) { hideThen ->
        CategoryPreview(name = name.text, colorIndex = colorIndex, iconKey = iconKey)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (name.text.isNotBlank()) hideThen { onConfirm(name.text, colorIndex) } }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        LaunchedEffect(Unit) { focus.requestFocus() }
        Text("Colour", style = MaterialTheme.typography.titleSmall)
        CategoryColorPicker(selected = colorIndex, onSelect = { colorIndex = it })
    }
}

/** Pastel tile showing how the category will look, updated as the name and colour change. */
@Composable
private fun CategoryPreview(name: String, colorIndex: Int, iconKey: String) {
    val palette = CategoryPalette.forIndex(colorIndex)
    val container by animateColorAsState(palette.container, label = "preview-container")
    val content by animateColorAsState(palette.onContainer, label = "preview-content")
    val accent by animateColorAsState(palette.accent, label = "preview-accent")
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScallopBadge(spec = palette.shape, color = accent, size = 48.dp) {
                Icon(CategoryIcons.forKey(iconKey), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Text(
                name.ifBlank { "Category name" },
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (name.isBlank()) content.copy(alpha = 0.6f) else content,
            )
        }
    }
}

/**
 * Row of the six palette colours. The picked one turns into its scalloped badge shape with a
 * check mark; the others are plain circles.
 */
@Composable
fun CategoryColorPicker(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        CategoryPalette.all.forEachIndexed { index, palette ->
            val isSelected = index == selected
            val name = CategoryPalette.names[index]
            Box(
                Modifier
                    .size(48.dp)
                    .selectable(selected = isSelected, onClick = { onSelect(index) }, role = Role.RadioButton)
                    .semantics { contentDescription = if (isSelected) "$name, selected" else name },
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = isSelected,
                    transitionSpec = {
                        (scaleIn(spring(dampingRatio = 0.5f)) + fadeIn()) togetherWith (scaleOut() + fadeOut())
                    },
                    contentAlignment = Alignment.Center,
                    label = "swatch-$index",
                ) { checked ->
                    if (checked) {
                        ScallopBadge(spec = palette.shape, color = palette.accent, size = 48.dp) {
                            Icon(StashIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    } else {
                        Box(Modifier.size(36.dp).background(palette.accent, CircleShape))
                    }
                }
            }
        }
    }
}
