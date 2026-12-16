package io.github.tanmayvaity.stash.core.domain.model

/**
 * A category links can be sorted into. [colorIndex] points into the design system palette and
 * picks the badge shape; [colorArgb], when set, is a colour picked on the colour wheel and
 * replaces the palette colour.
 */
data class Category(
    val id: Long,
    val name: String,
    val colorIndex: Int,
    val iconKey: String,
    val colorArgb: Int? = null,
)
