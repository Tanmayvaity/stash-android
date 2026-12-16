package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ShapesTest {
    @Test
    fun `single item is rounded on both ends`() {
        assertEquals(GroupedCorners(24.dp, 24.dp), groupedCorners(0, 1))
    }

    @Test
    fun `first middle and last items get outer corners only at the ends`() {
        assertEquals(GroupedCorners(24.dp, 6.dp), groupedCorners(0, 3))
        assertEquals(GroupedCorners(6.dp, 6.dp), groupedCorners(1, 3))
        assertEquals(GroupedCorners(6.dp, 24.dp), groupedCorners(2, 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `index outside the group is rejected`() {
        groupedCorners(3, 3)
    }

    @Test
    fun `category palette wraps any index`() {
        assertEquals(CategoryPalette.Blue, CategoryPalette.forIndex(0))
        assertEquals(CategoryPalette.Blue, CategoryPalette.forIndex(6))
        assertEquals(CategoryPalette.Yellow, CategoryPalette.forIndex(-1))
    }
}
