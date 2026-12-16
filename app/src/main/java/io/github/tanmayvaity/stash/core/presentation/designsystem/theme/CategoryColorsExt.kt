package io.github.tanmayvaity.stash.core.presentation.designsystem.theme

import io.github.tanmayvaity.stash.core.domain.model.Category

/** Palette colours for this category, or the neutral set for Unsorted (null). */
/** A category's colours in the current theme's category palette ([LocalCategoryColors]). */
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

val Category?.colors: CategoryColors
    @Composable @ReadOnlyComposable
    get() {
        val set = LocalCategoryColors.current
        return this?.takeUnless { it.isUnsorted }?.let { set.resolve(it.colorIndex, it.colorArgb) } ?: set.neutral
    }

const val UNSORTED_LABEL = "Unsorted"
