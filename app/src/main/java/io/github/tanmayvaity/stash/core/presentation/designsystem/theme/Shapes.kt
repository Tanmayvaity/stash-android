package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Parameters of a scalloped (wavy-edged) badge: [lobes] bumps of relative depth [amplitude]. */
@Immutable
data class ScallopSpec(val lobes: Int, val amplitude: Float) {
    companion object {
        val Cookie = ScallopSpec(9, 0.07f)
        val Sunny = ScallopSpec(8, 0.12f)
        val Clover = ScallopSpec(4, 0.16f)
        val Soft = ScallopSpec(12, 0.06f)
        val Flower = ScallopSpec(5, 0.09f)
        val Gem = ScallopSpec(6, 0.10f)
    }
}

/**
 * Expressive badge shape: a circle whose radius follows `R * (1 + a * cos(n * t))`,
 * the same curve the mockup draws for category badges and share targets.
 */
class ScallopShape(private val spec: ScallopSpec, private val steps: Int = 120) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val half = min(size.width, size.height) / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val base = half / (1f + spec.amplitude)
        val path = Path()
        for (i in 0 until steps) {
            val t = i.toDouble() / steps * 2.0 * PI
            val r = base * (1f + spec.amplitude * cos(spec.lobes * t).toFloat())
            val x = cx + r * sin(t).toFloat()
            val y = cy - r * cos(t).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/** Corner radii for one item of a grouped list: [top] corners and [bottom] corners. */
data class GroupedCorners(val top: Dp, val bottom: Dp)

/**
 * Items in a grouped list share small inner corners and get large corners at the ends of
 * the group, like the link cards and settings rows in the mockup.
 */
fun groupedCorners(index: Int, count: Int, outer: Dp = 24.dp, inner: Dp = 6.dp): GroupedCorners {
    require(count > 0 && index in 0 until count) { "index $index out of 0 until $count" }
    val top = if (index == 0) outer else inner
    val bottom = if (index == count - 1) outer else inner
    return GroupedCorners(top, bottom)
}

fun groupedShape(index: Int, count: Int, outer: Dp = 24.dp, inner: Dp = 6.dp): RoundedCornerShape {
    val c = groupedCorners(index, count, outer, inner)
    return RoundedCornerShape(topStart = c.top, topEnd = c.top, bottomStart = c.bottom, bottomEnd = c.bottom)
}
