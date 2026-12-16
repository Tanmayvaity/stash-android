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

class GruvboxCategoryColorsTest {
    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    @Test
    fun tagTextIsReadableAndBadgeIconsShow() {
        listOf("light" to GruvboxCategoryColors.Light, "dark" to GruvboxCategoryColors.Dark).forEach { (mode, set) ->
            (set.all + set.neutral).forEachIndexed { i, c ->
                val text = contrast(c.onContainer, c.container)
                assertTrue("$mode #$i tag text $text", text >= 4.5f)
            }
            set.all.forEachIndexed { i, c ->
                val icon = contrast(Color.White, c.accent)
                assertTrue("$mode #$i badge icon $icon", icon >= 3f)
            }
        }
    }
}
