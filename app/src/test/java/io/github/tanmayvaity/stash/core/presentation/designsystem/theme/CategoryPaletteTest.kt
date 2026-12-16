package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryPaletteTest {
    private fun contrast(a: Color, b: Color) = ColorUtils.calculateContrast(a.toArgb(), b.toArgb())

    @Test
    fun pickedColoursStayReadable() {
        val seeds = listOf(Color.Yellow, Color.Cyan, Color.Red, Color(0xFF00FF66), Color.White, Color.Black, Color(0xFFFFB300))
        seeds.forEach { seed ->
            val c = CategoryPalette.fromSeed(seed)
            assertTrue("white on accent for $seed", contrast(Color.White, c.accent) >= 3.0)
            assertTrue("text on container for $seed", contrast(c.onContainer, c.container) >= 4.5)
        }
    }

    @Test
    fun resolveUsesThePickedColourButKeepsThePaletteShape() {
        assertEquals(CategoryPalette.Green, CategoryPalette.resolve(4, null))
        val picked = CategoryPalette.resolve(4, Color(0xFFFF6600).toArgb())
        assertEquals(CategoryPalette.Green.shape, picked.shape)
        assertTrue(picked != CategoryPalette.Green)
    }
}
