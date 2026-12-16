package io.github.tanmayvaity.stash.core.designsystem.theme

import io.github.tanmayvaity.stash.core.model.Category

/** Palette colours for this category, or the neutral set for Unsorted (null). */
val Category?.colors: CategoryColors
    get() = this?.let { CategoryPalette.resolve(it.colorIndex, it.colorArgb) } ?: CategoryPalette.Neutral

const val UNSORTED_LABEL = "Unsorted"
