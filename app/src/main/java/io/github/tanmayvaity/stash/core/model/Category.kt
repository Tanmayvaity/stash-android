package io.github.tanmayvaity.stash.core.model

/** A category links can be sorted into. [colorIndex] points into the design system palette. */
data class Category(
    val id: Long,
    val name: String,
    val colorIndex: Int,
    val iconKey: String,
)
