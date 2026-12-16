package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val StashShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Stash's Material 3 theme: a monochrome black and white base with pastel category colours
 * (see [CategoryPalette]) and Roboto Flex type. With [wallpaperColors] the base colours come
 * from the wallpaper (Material You) instead, and with [gruvbox] from the Gruvbox palette;
 * category colours stay the same either way.
 */
@Composable
fun StashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    wallpaperColors: Boolean = false,
    gruvbox: Boolean = false,
    content: @Composable () -> Unit,
) {
    val categoryColors = when {
        !gruvbox -> CategoryPalette.Pastel
        darkTheme -> GruvboxCategoryColors.Dark
        else -> GruvboxCategoryColors.Light
    }
    CompositionLocalProvider(LocalCategoryColors provides categoryColors) {
        MaterialTheme(
            colorScheme = stashColorScheme(darkTheme, wallpaperColors, gruvbox),
            typography = StashTypography,
            shapes = StashShapes,
            content = content,
        )
    }
}

/**
 * Stash's own monochrome colours, the wallpaper's (Material You) when [wallpaper] is true, or
 * Gruvbox's when [gruvbox] is true.
 */
@Composable
fun stashColorScheme(dark: Boolean, wallpaper: Boolean, gruvbox: Boolean = false): ColorScheme {
    if (gruvbox) return if (dark) GruvboxDarkColors else GruvboxLightColors
    if (!wallpaper) return if (dark) DarkColors else LightColors
    val context = LocalContext.current
    return remember(context, dark) { if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context) }
}
