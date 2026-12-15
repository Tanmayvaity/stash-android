package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.core.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** All categories in display order. */
    fun observeCategories(): Flow<List<Category>>
}
