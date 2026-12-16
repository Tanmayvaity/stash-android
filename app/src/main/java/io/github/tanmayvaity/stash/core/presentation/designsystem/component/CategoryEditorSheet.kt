package io.github.tanmayvaity.stash.core.presentation.designsystem.component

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import com.github.skydoves.colorpicker.compose.BrightnessSlider
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.CategoryIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryPalette
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.LocalCategoryColors

/**
 * Bottom sheet that creates or edits a category: a live preview tile, a name field, palette
 * swatches as quick presets, and a colour wheel with a brightness slider for any other colour.
 * Used by Save and by the Categories screen.
 *
 * [onConfirm] gets the name, the palette index (it also picks the badge shape) and the colour
 * picked on the wheel as ARGB, or null when a palette swatch is picked.
 *
 * @param initialColorIndex the palette colour picked when the sheet opens; for a new category
 *   pass the next palette colour, the one Stash would have chosen on its own
 * @param initialColorArgb a colour-wheel colour the category already has
 */
@Composable
fun CategoryEditorSheet(
    title: String,
    confirmLabel: String,
    initialColorIndex: Int,
    onConfirm: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    initialColorArgb: Int? = null,
    iconKey: String = "folder",
) {
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialName, TextRange(initialName.length)))
    }
    var colorIndex by rememberSaveable { mutableIntStateOf(Math.floorMod(initialColorIndex, CategoryPalette.all.size)) }
    var colorArgb by rememberSaveable { mutableStateOf(initialColorArgb) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    StashActionSheet(
        title = title,
        onDismiss = onDismiss,
        confirmLabel = confirmLabel,
        onConfirm = { onConfirm(name.text, colorIndex, colorArgb) },
        confirmEnabled = name.text.isNotBlank(),
    ) { hideThen ->
        CategoryPreview(name = name.text, colors = LocalCategoryColors.current.resolve(colorIndex, colorArgb), iconKey = iconKey)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        LaunchedEffect(Unit) { if (initialName.isEmpty()) focus.requestFocus() }
        Text("Colour", style = MaterialTheme.typography.titleSmall)
        CategoryColorPicker(
            colorIndex = colorIndex,
            colorArgb = colorArgb,
            onPreset = { colorIndex = it; colorArgb = null },
            onCustom = { colorArgb = it; focusManager.clearFocus() },
        )
    }
}

/**
 * Palette swatches over a drag-to-pick colour wheel and a brightness slider. A swatch moves the
 * wheel to its colour; dragging the wheel or the slider picks a custom colour.
 */
@Composable
fun CategoryColorPicker(
    colorIndex: Int,
    colorArgb: Int?,
    onPreset: (index: Int) -> Unit,
    onCustom: (argb: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val controller = rememberColorPickerController()
    val palette = LocalCategoryColors.current
    val start = remember { colorArgb?.let(::Color) ?: palette.forIndex(colorIndex).accent }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PaletteSwatches(
            selected = colorIndex.takeIf { colorArgb == null },
            onSelect = { index ->
                onPreset(index)
                controller.selectByColor(palette.all[index].accent, fromUser = false)
            },
        )
        HsvColorPicker(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(220.dp)
                .semantics { contentDescription = "Colour wheel. Drag to pick a colour." },
            controller = controller,
            initialColor = start,
            onColorChanged = { envelope -> if (envelope.fromUser) onCustom(envelope.color.toArgb()) },
        )
        BrightnessSlider(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .semantics { contentDescription = "Brightness" },
            controller = controller,
            initialColor = start,
            borderRadius = 16.dp,
            borderSize = 0.dp,
            wheelRadius = 12.dp,
        )
    }
}

/** Pastel tile showing how the category will look, updated as the name and colour change. */
@Composable
private fun CategoryPreview(name: String, colors: CategoryColors, iconKey: String) {
    val palette = colors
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
 * check mark; the others are plain circles. [selected] is null while a wheel colour is picked.
 */
@Composable
private fun PaletteSwatches(selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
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
