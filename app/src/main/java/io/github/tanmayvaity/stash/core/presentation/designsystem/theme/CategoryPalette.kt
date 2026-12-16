package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

/**
 * A pastel colour set for one category, with the scalloped badge shape that goes with it.
 *
 * @property container pastel fill used for tags and category cards
 * @property onContainer text and icon colour on top of [container]
 * @property accent stronger colour used for dots and filled badges
 */
@Immutable
data class CategoryColors(
    val container: Color,
    val onContainer: Color,
    val accent: Color,
    val shape: ScallopSpec,
)

/** Category colours from the mockup. Categories store an index into [all]. */
object CategoryPalette {
    val Blue = CategoryColors(Color(0xFFD3E3FD), Color(0xFF0842A0), Color(0xFF0B57D0), ScallopSpec.Cookie)
    val Purple = CategoryColors(Color(0xFFEADDFF), Color(0xFF4F378B), Color(0xFF6750A4), ScallopSpec.Sunny)
    val Orange = CategoryColors(Color(0xFFFFDBCB), Color(0xFF6E2C00), Color(0xFFA0430A), ScallopSpec.Clover)
    val Pink = CategoryColors(Color(0xFFFFD9E2), Color(0xFF7D1D42), Color(0xFFB4306A), ScallopSpec.Soft)
    val Green = CategoryColors(Color(0xFFC4EED0), Color(0xFF0D5220), Color(0xFF146C2E), ScallopSpec.Flower)
    val Yellow = CategoryColors(Color(0xFFFFDF99), Color(0xFF5B4300), Color(0xFF7D5E00), ScallopSpec.Gem)

    /** Neutral colours for links that are not in any category. */
    val Neutral = CategoryColors(Color(0xFFE2E2E2), Color(0xFF474747), Color(0xFF777777), ScallopSpec.Soft)

    val all: List<CategoryColors> = listOf(Blue, Purple, Orange, Pink, Green, Yellow)

    /** Spoken names for [all], in the same order. */
    val names: List<String> = listOf("Blue", "Purple", "Orange", "Pink", "Green", "Yellow")

    /** Returns the colours for [index], wrapping around so any stored index is valid. */
    fun forIndex(index: Int): CategoryColors = all[Math.floorMod(index, all.size)]

    /** The colours for a category: its picked colour when there is one, else its palette colour. */
    fun resolve(index: Int, argb: Int?): CategoryColors =
        if (argb == null) forIndex(index) else fromSeed(Color(argb), forIndex(index).shape)

    /**
     * Builds a readable set from any colour, in the same style as the palette: a pale container,
     * dark text on it, and an accent dark enough for white icons.
     */
    fun fromSeed(seed: Color, shape: ScallopSpec = ScallopSpec.Cookie): CategoryColors {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(seed.toArgb(), hsl)
        val (h, s, l) = hsl
        fun tone(sat: Float, light: Float) = Color(ColorUtils.HSLToColor(floatArrayOf(h, sat.coerceIn(0f, 1f), light)))
        // The accent follows the picked brightness, then darkens until white icons on it pass 3:1.
        var light = l.coerceIn(0.2f, 0.45f)
        var accent = tone(s.coerceAtMost(0.85f), light)
        while (ColorUtils.calculateContrast(android.graphics.Color.WHITE, accent.toArgb()) < 3.0 && light > 0.2f) {
            light -= 0.02f
            accent = tone(s.coerceAtMost(0.85f), light)
        }
        return CategoryColors(
            container = tone(s.coerceAtMost(0.75f), 0.89f),
            onContainer = tone(s.coerceAtMost(0.8f), 0.22f),
            accent = accent,
            shape = shape,
        )
    }
}
