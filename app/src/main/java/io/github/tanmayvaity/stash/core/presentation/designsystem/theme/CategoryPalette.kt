package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.staticCompositionLocalOf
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

/**
 * One full set of category colours: the six a category's stored index picks from, the
 * neutral set for Unsorted, and their spoken names.
 */
@Immutable
class CategoryColorSet(val all: List<CategoryColors>, val neutral: CategoryColors, val names: List<String>) {
    fun forIndex(index: Int): CategoryColors = all[Math.floorMod(index, all.size)]

    /** A category's picked colour when there is one (always pastel style), else its set colour. */
    fun resolve(index: Int, argb: Int?): CategoryColors =
        if (argb == null) forIndex(index) else CategoryPalette.fromSeed(Color(argb), forIndex(index).shape)
}

/** The category colours in use; Stash's pastels unless the theme says otherwise. */
val LocalCategoryColors = staticCompositionLocalOf { CategoryPalette.Pastel }

/** Gruvbox accents for categories (MIT licensed palette), in the same slots as the pastels. */
object GruvboxCategoryColors {
    private val shapes = CategoryPalette.all.map { it.shape }
    private val names = listOf("Blue", "Purple", "Orange", "Red", "Green", "Yellow")

    // Gruvbox's faded accents: dark enough for white icons on badges in both modes.
    private val accents = listOf(0xFF076678, 0xFF8F3F71, 0xFFAF3A03, 0xFF9D0006, 0xFF79740E, 0xFFB57614).map { Color(it) }
    // Gruvbox's bright (dark-mode) accents, used for text on dark tags.
    private val bright = listOf(0xFF83A598, 0xFFD3869B, 0xFFFE8019, 0xFFFB4934, 0xFFB8BB26, 0xFFFABD2F).map { Color(it) }

    val Light = CategoryColorSet(
        all = accents.mapIndexed { i, accent ->
            CategoryColors(
                container = lerp(Color(0xFFFBF1C7), accent, 0.18f),
                onContainer = lerp(accent, Color(0xFF282828), 0.45f),
                accent = accent,
                shape = shapes[i],
            )
        },
        neutral = CategoryColors(Color(0xFFD5C4A1), Color(0xFF3C3836), Color(0xFF7C6F64), ScallopSpec.Soft),
        names = names,
    )

    val Dark = CategoryColorSet(
        all = accents.mapIndexed { i, accent ->
            CategoryColors(
                container = lerp(Color(0xFF32302F), accent, 0.35f),
                onContainer = lerp(bright[i], Color(0xFFFBF1C7), 0.35f),
                accent = accent,
                shape = shapes[i],
            )
        },
        neutral = CategoryColors(Color(0xFF504945), Color(0xFFEBDBB2), Color(0xFFA89984), ScallopSpec.Soft),
        names = names,
    )
}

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

    val Pastel: CategoryColorSet by lazy { CategoryColorSet(all, Neutral, names) }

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
