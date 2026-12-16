package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** All categories in display order. */
    fun observeCategories(): Flow<List<Category>>

    /** All categories in display order with how many links each holds. */
    fun observeCategoriesWithCounts(): Flow<List<CategoryWithCount>>

    /** How many links are in Unsorted (stored with no category). */
    fun observeUnsortedCount(): Flow<Int>

    suspend fun findByName(name: String): Category?

    /** Adds a category at the end of the list and returns it. */
    suspend fun createCategory(name: String, colorIndex: Int, iconKey: String, colorArgb: Int? = null): Category

    suspend fun renameCategory(id: Long, name: String)

    /** Sets the category's palette colour and, when [colorArgb] is set, its picked colour. */
    suspend fun setCategoryColor(id: Long, colorIndex: Int, colorArgb: Int? = null)

    /** Pins exactly the categories in [ids] to the home screen and unpins the others. */
    suspend fun setPinnedCategories(ids: Set<Long>)

    suspend fun setPinned(id: Long, pinned: Boolean)

    /** Deletes the category; its links become Unsorted and its site rules are removed. */
    suspend fun deleteCategory(id: Long)
}
