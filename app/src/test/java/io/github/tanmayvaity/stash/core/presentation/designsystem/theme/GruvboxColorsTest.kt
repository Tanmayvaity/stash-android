package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Gruvbox text and buttons stay readable: WCAG AA needs a contrast of at least 4.5. */
class GruvboxColorsTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    private fun assertReadable(name: String, fg: Color, bg: Color) {
        val ratio = contrast(fg, bg)
        assertTrue("$name contrast $ratio", ratio >= 4.5f)
    }

    @Test
    fun lightSchemeMeetsContrast() = with(GruvboxLightColors) {
        assertReadable("onSurface", onSurface, surface)
        assertReadable("onPrimary", onPrimary, primary)
        assertReadable("onSurfaceVariant", onSurfaceVariant, surface)
        assertReadable("onSurface on container", onSurface, surfaceContainerHighest)
    }

    @Test
    fun darkSchemeMeetsContrast() = with(GruvboxDarkColors) {
        assertReadable("onSurface", onSurface, surface)
        assertReadable("onPrimary", onPrimary, primary)
        assertReadable("onSurfaceVariant", onSurfaceVariant, surface)
        assertReadable("onSurface on container", onSurface, surfaceContainerHighest)
    }
}
