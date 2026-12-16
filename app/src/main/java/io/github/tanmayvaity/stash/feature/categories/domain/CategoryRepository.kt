package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** All categories in display order. */
    fun observeCategories(): Flow<List<Category>>

    /** All categories in display order with how many links each holds. */
    fun observeCategoriesWithCounts(): Flow<List<CategoryWithCount>>

    suspend fun findByName(name: String): Category?

    /** Adds a category at the end of the list and returns it. */
    suspend fun createCategory(name: String, colorIndex: Int, iconKey: String): Category

    suspend fun renameCategory(id: Long, name: String)

    /** Sets the category's palette colour (an index into the category palette). */
    suspend fun setCategoryColor(id: Long, colorIndex: Int)

    /** Deletes the category; its links become Unsorted and its site rules are removed. */
    suspend fun deleteCategory(id: Long)
}
