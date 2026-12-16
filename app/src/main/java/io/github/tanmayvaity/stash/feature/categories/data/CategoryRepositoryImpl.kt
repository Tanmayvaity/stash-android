package io.github.tanmayvaity.stash.feature.categories.data

import io.github.tanmayvaity.stash.core.data.database.dao.CategoryDao
import io.github.tanmayvaity.stash.core.data.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.data.database.toModel
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
    private val clock: Clock,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override fun observeCategoriesWithCounts(): Flow<List<CategoryWithCount>> =
        dao.observeWithCounts().map { rows -> rows.map { CategoryWithCount(it.category.toModel(), it.linkCount) } }

    override fun observeUnsortedCount(): Flow<Int> = dao.observeUnsortedCount()

    override suspend fun renameCategory(id: Long, name: String) {
        val current = dao.getAll().find { it.id == id } ?: return
        dao.update(current.copy(name = name.trim()))
    }

    override suspend fun setCategoryColor(id: Long, colorIndex: Int, colorArgb: Int?) {
        val current = dao.getAll().find { it.id == id } ?: return
        dao.update(current.copy(colorIndex = colorIndex, colorArgb = colorArgb))
    }

    override suspend fun setPinnedCategories(ids: Set<Long>) = dao.pinOnly(ids)

    override suspend fun setPinned(id: Long, pinned: Boolean) = dao.setPinned(id, pinned)

    override suspend fun deleteCategory(id: Long) = dao.deleteById(id)

    override suspend fun findByName(name: String): Category? = dao.getByName(name.trim())?.toModel()

    override suspend fun createCategory(name: String, colorIndex: Int, iconKey: String, colorArgb: Int?): Category {
        val entity = CategoryEntity(
            name = name.trim(),
            colorIndex = colorIndex,
            colorArgb = colorArgb,
            iconKey = iconKey,
            position = dao.nextPosition(),
            createdAt = clock.millis(),
        )
        return entity.copy(id = dao.insert(entity)).toModel()
    }
}
