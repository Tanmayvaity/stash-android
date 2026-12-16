package io.github.tanmayvaity.stash.feature.settings.presentation.component

import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.luminance
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.stashColorScheme
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode

private val ThemeMode.label: String
    get() = when (this) {
        ThemeMode.System -> "System"
        ThemeMode.Light -> "Light"
        ThemeMode.Dark -> "Dark"
    }

private val ThemeMode.icon: ImageVector
    get() = when (this) {
        ThemeMode.System -> StashIcons.Smartphone
        ThemeMode.Light -> StashIcons.Sun
        ThemeMode.Dark -> StashIcons.Moon
    }

private val ThemeMode.hint: String
    get() = when (this) {
        ThemeMode.System -> "Follows your phone's dark theme setting"
        ThemeMode.Light -> "Always light"
        ThemeMode.Dark -> "Always dark"
    }

/**
 * Appearance settings: the theme as an M3 Expressive connected button group (System, Light,
 * Dark), then the base colours as two preview tiles (Stash or Wallpaper).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppearancePicker(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    colorStyle: ColorStyle,
    onColorStyle: (ColorStyle) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceContainer, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Theme", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(selected.hint, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        ThemeButtons(selected = selected, onSelect = onSelect)
        Text(
            "Colours",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 8.dp),
        )
        val dark = colors.background.luminance() < 0.5f
        val schemes = ColorStyle.entries.associateWith { style ->
            stashColorScheme(dark, wallpaper = style == ColorStyle.Wallpaper, gruvbox = style == ColorStyle.Gruvbox)
        }
        // Side by side when each tile gets enough room, otherwise one per row.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 8.dp
            val perTile = (maxWidth - gap * (ColorStyle.entries.size - 1)) / ColorStyle.entries.size
            if (perTile >= 132.dp) {
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    ColorStyle.entries.forEach { style ->
                        ColorStyleTile(
                            style = style,
                            scheme = schemes.getValue(style),
                            selected = style == colorStyle,
                            onClick = { onColorStyle(style) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(gap)) {
                    ColorStyle.entries.forEach { style ->
                        ColorStyleTile(
                            style = style,
                            scheme = schemes.getValue(style),
                            selected = style == colorStyle,
                            onClick = { onColorStyle(style) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/**
 * System, Light and Dark as a connected button group. On narrow screens or with large text the
 * icons go first, and if even the words don't fit side by side the buttons stack, so a label is
 * never broken across lines.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeButtons(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val options = ThemeMode.entries
    val labelStyle = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widest = remember(labelStyle, density) {
        with(density) { options.maxOf { measurer.measure(it.label, labelStyle).size.width }.toDp() }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = ButtonGroupDefaults.ConnectedSpaceBetween
        val perButton = (maxWidth - gap * (options.size - 1)) / options.size
        val padding = 12.dp
        val withIcon = padding * 2 + ToggleButtonDefaults.IconSize + ToggleButtonDefaults.IconSpacing + widest
        val textOnly = padding * 2 + widest
        val showIcons = perButton >= withIcon
        val stacked = perButton < textOnly
        val buttonColors = ToggleButtonDefaults.toggleButtonColors(
            containerColor = colors.surfaceContainerHighest,
            contentColor = colors.onSurface,
        )

        @Composable
        fun Content(mode: ThemeMode) {
            if (showIcons || stacked) {
                Icon(mode.icon, contentDescription = null, modifier = Modifier.size(ToggleButtonDefaults.IconSize))
                Spacer(Modifier.width(ToggleButtonDefaults.IconSpacing))
            }
            Text(mode.label, style = labelStyle, maxLines = 1, softWrap = false)
        }

        if (stacked) {
            Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(gap)) {
                options.forEach { mode ->
                    ToggleButton(
                        checked = mode == selected,
                        onCheckedChange = { onSelect(mode) },
                        colors = buttonColors,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { role = Role.RadioButton },
                    ) { Content(mode) }
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                options.forEachIndexed { index, mode ->
                    ToggleButton(
                        checked = mode == selected,
                        onCheckedChange = { onSelect(mode) },
                        shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        colors = buttonColors,
                        contentPadding = PaddingValues(horizontal = padding),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .semantics { role = Role.RadioButton },
                    ) { Content(mode) }
                }
            }
        }
    }
}

private val ColorStyle.label: String
    get() = when (this) {
        ColorStyle.Stash -> "Stash"
        ColorStyle.Wallpaper -> "Wallpaper"
        ColorStyle.Gruvbox -> "Gruvbox"
    }

private val ColorStyle.hint: String
    get() = when (this) {
        ColorStyle.Stash -> "Black and white"
        ColorStyle.Wallpaper -> "Material You, from your wallpaper"
        ColorStyle.Gruvbox -> "Warm retro colours"
    }

/** A colour style with a sample of its primary, secondary and tertiary colours. */
@Composable
private fun ColorStyleTile(
    style: ColorStyle,
    scheme: ColorScheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(if (selected) 24.dp else 16.dp, label = "tile-corner")
    val border by animateColorAsState(if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0f), label = "tile-border")
    Surface(
        shape = RoundedCornerShape(corner),
        color = colors.surfaceContainerHighest,
        border = BorderStroke(2.dp, border),
        modifier = modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf(scheme.primary, scheme.secondary, scheme.tertiary).forEachIndexed { i, swatch ->
                    Box(
                        Modifier
                            .padding(start = if (i == 0) 0.dp else 4.dp)
                            .size(20.dp)
                            .background(swatch, CircleShape)
                            .border(1.dp, colors.outlineVariant, CircleShape),
                    )
                }
                Spacer(Modifier.weight(1f))
                if (selected) {
                    Box(Modifier.size(24.dp).background(colors.primary, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(StashIcons.Check, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Text(style.label, style = MaterialTheme.typography.titleSmall)
            Text(style.hint, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}
