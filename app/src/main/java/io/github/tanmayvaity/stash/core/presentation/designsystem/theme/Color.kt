package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Monochrome base palette taken from the Android mockup. */
object StashColors {
    val Black = Color(0xFF000000)
    val White = Color(0xFFFFFFFF)
    val Background = Color(0xFFFAFAFA)
    val Ink = Color(0xFF1B1B1B)
    val InkVariant = Color(0xFF474747)
    val Outline = Color(0xFF777777)
    val OutlineVariant = Color(0xFFC6C6C6)
    val ContainerLow = Color(0xFFF4F4F4)
    val Container = Color(0xFFEEEEEE)
    val ContainerHigh = Color(0xFFE8E8E8)
    val ContainerHighest = Color(0xFFE2E2E2)
    val InverseSurface = Color(0xFF2F2F2F)
    val InverseOnSurface = Color(0xFFF1F1F1)
    val ErrorContainer = Color(0xFFF9DEDC)
    val OnErrorContainer = Color(0xFF8C1D18)
    val Success = Color(0xFF146C2E)
}

internal val LightColors = lightColorScheme(
    primary = StashColors.Black,
    onPrimary = StashColors.White,
    primaryContainer = StashColors.Black,
    onPrimaryContainer = StashColors.White,
    secondary = StashColors.InkVariant,
    onSecondary = StashColors.White,
    secondaryContainer = StashColors.ContainerHighest,
    onSecondaryContainer = StashColors.Ink,
    tertiary = StashColors.InkVariant,
    onTertiary = StashColors.White,
    background = StashColors.Background,
    onBackground = StashColors.Ink,
    surface = StashColors.Background,
    onSurface = StashColors.Ink,
    surfaceVariant = StashColors.ContainerHighest,
    onSurfaceVariant = StashColors.InkVariant,
    surfaceDim = StashColors.ContainerHighest,
    surfaceBright = StashColors.Background,
    surfaceContainerLowest = StashColors.White,
    surfaceContainerLow = StashColors.ContainerLow,
    surfaceContainer = StashColors.Container,
    surfaceContainerHigh = StashColors.ContainerHigh,
    surfaceContainerHighest = StashColors.ContainerHighest,
    outline = StashColors.Outline,
    outlineVariant = StashColors.OutlineVariant,
    inverseSurface = StashColors.InverseSurface,
    inverseOnSurface = StashColors.InverseOnSurface,
    inversePrimary = StashColors.White,
    errorContainer = StashColors.ErrorContainer,
    onErrorContainer = StashColors.OnErrorContainer,
    scrim = StashColors.Black,
)

internal val DarkColors = darkColorScheme(
    primary = StashColors.White,
    onPrimary = StashColors.Black,
    primaryContainer = StashColors.White,
    onPrimaryContainer = StashColors.Black,
    secondary = Color(0xFFC6C6C6),
    onSecondary = StashColors.Black,
    secondaryContainer = Color(0xFF3A3A3A),
    onSecondaryContainer = Color(0xFFE2E2E2),
    tertiary = Color(0xFFC6C6C6),
    onTertiary = StashColors.Black,
    background = Color(0xFF121212),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF3A3A3A),
    onSurfaceVariant = Color(0xFFC6C6C6),
    surfaceContainerLowest = Color(0xFF0C0C0C),
    surfaceContainerLow = Color(0xFF1B1B1B),
    surfaceContainer = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFF2A2A2A),
    surfaceContainerHighest = Color(0xFF353535),
    outline = Color(0xFF919191),
    outlineVariant = Color(0xFF474747),
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF2F2F2F),
    inversePrimary = StashColors.Black,
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = StashColors.ErrorContainer,
    scrim = StashColors.Black,
)
