package io.github.tanmayvaity.stash.feature.categories.domain.model

import io.github.tanmayvaity.stash.core.model.Category

data class CategoryWithCount(val category: Category, val linkCount: Int)
