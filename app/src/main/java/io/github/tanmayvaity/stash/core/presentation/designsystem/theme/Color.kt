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

/** The Gruvbox palette (MIT licensed, github.com/morhetz/gruvbox), light and dark. */
object GruvboxColors {
    // Dark
    val DarkBg0Hard = Color(0xFF1D2021)
    val DarkBg0 = Color(0xFF282828)
    val DarkBg0Soft = Color(0xFF32302F)
    val DarkBg1 = Color(0xFF3C3836)
    val DarkBg2 = Color(0xFF504945)
    val DarkBg3 = Color(0xFF665C54)
    val DarkFg = Color(0xFFEBDBB2)
    val DarkFg2 = Color(0xFFD5C4A1)
    val DarkGray = Color(0xFFA89984)
    val DarkRed = Color(0xFFFB4934)
    val DarkYellow = Color(0xFFFABD2F)
    val DarkAqua = Color(0xFF8EC07C)
    val DarkPurple = Color(0xFFD3869B)

    // Light
    val LightBg0Hard = Color(0xFFF9F5D7)
    val LightBg0 = Color(0xFFFBF1C7)
    val LightBg0Soft = Color(0xFFF2E5BC)
    val LightBg1 = Color(0xFFEBDBB2)
    val LightBg2 = Color(0xFFD5C4A1)
    val LightBg3 = Color(0xFFBDAE93)
    val LightFg = Color(0xFF3C3836)
    val LightFg2 = Color(0xFF504945)
    val LightGray = Color(0xFF7C6F64)
    val LightFg3 = Color(0xFF665C54)
    val LightRed = Color(0xFF9D0006)
    val LightOrange = Color(0xFFAF3A03)
    val LightYellow = Color(0xFFB57614)
    val LightAqua = Color(0xFF427B58)
    val LightPurple = Color(0xFF8F3F71)
}

internal val GruvboxLightColors = lightColorScheme(
    primary = GruvboxColors.LightOrange,
    onPrimary = GruvboxColors.LightBg0,
    primaryContainer = GruvboxColors.LightOrange,
    onPrimaryContainer = GruvboxColors.LightBg0,
    secondary = GruvboxColors.LightAqua,
    onSecondary = GruvboxColors.LightBg0,
    secondaryContainer = GruvboxColors.LightBg2,
    onSecondaryContainer = GruvboxColors.LightFg,
    tertiary = GruvboxColors.LightPurple,
    onTertiary = GruvboxColors.LightBg0,
    background = GruvboxColors.LightBg0,
    onBackground = GruvboxColors.LightFg,
    surface = GruvboxColors.LightBg0,
    onSurface = GruvboxColors.LightFg,
    surfaceVariant = GruvboxColors.LightBg2,
    // fg3 rather than gray: gray is just under AA contrast on bg0.
    onSurfaceVariant = GruvboxColors.LightFg3,
    surfaceDim = GruvboxColors.LightBg2,
    surfaceBright = GruvboxColors.LightBg0Hard,
    surfaceContainerLowest = GruvboxColors.LightBg0Hard,
    surfaceContainerLow = GruvboxColors.LightBg0Soft,
    surfaceContainer = GruvboxColors.LightBg1,
    surfaceContainerHigh = Color(0xFFE0CFA6),
    surfaceContainerHighest = GruvboxColors.LightBg2,
    outline = GruvboxColors.LightGray,
    outlineVariant = GruvboxColors.LightBg3,
    inverseSurface = GruvboxColors.LightFg,
    inverseOnSurface = GruvboxColors.LightBg0,
    inversePrimary = GruvboxColors.DarkYellow,
    error = GruvboxColors.LightRed,
    onError = GruvboxColors.LightBg0,
    errorContainer = Color(0xFFF6D3C4),
    onErrorContainer = GruvboxColors.LightRed,
    scrim = StashColors.Black,
)

internal val GruvboxDarkColors = darkColorScheme(
    primary = GruvboxColors.DarkYellow,
    onPrimary = GruvboxColors.DarkBg0,
    primaryContainer = GruvboxColors.DarkYellow,
    onPrimaryContainer = GruvboxColors.DarkBg0,
    secondary = GruvboxColors.DarkAqua,
    onSecondary = GruvboxColors.DarkBg0,
    secondaryContainer = GruvboxColors.DarkBg2,
    onSecondaryContainer = GruvboxColors.DarkFg,
    tertiary = GruvboxColors.DarkPurple,
    onTertiary = GruvboxColors.DarkBg0,
    background = GruvboxColors.DarkBg0,
    onBackground = GruvboxColors.DarkFg,
    surface = GruvboxColors.DarkBg0,
    onSurface = GruvboxColors.DarkFg,
    surfaceVariant = GruvboxColors.DarkBg2,
    onSurfaceVariant = GruvboxColors.DarkGray,
    surfaceDim = GruvboxColors.DarkBg0Hard,
    surfaceBright = GruvboxColors.DarkBg2,
    surfaceContainerLowest = GruvboxColors.DarkBg0Hard,
    surfaceContainerLow = GruvboxColors.DarkBg0Soft,
    surfaceContainer = GruvboxColors.DarkBg1,
    surfaceContainerHigh = Color(0xFF45403D),
    surfaceContainerHighest = GruvboxColors.DarkBg2,
    outline = GruvboxColors.DarkGray,
    outlineVariant = GruvboxColors.DarkBg3,
    inverseSurface = GruvboxColors.DarkFg,
    inverseOnSurface = GruvboxColors.DarkBg1,
    inversePrimary = GruvboxColors.LightOrange,
    error = GruvboxColors.DarkRed,
    onError = GruvboxColors.DarkBg0,
    errorContainer = Color(0xFF9D0006),
    onErrorContainer = GruvboxColors.DarkFg,
    scrim = StashColors.Black,
)
