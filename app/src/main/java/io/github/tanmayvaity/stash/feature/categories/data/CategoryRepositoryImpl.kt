package io.github.tanmayvaity.stash.feature.categories.data

import io.github.tanmayvaity.stash.core.database.dao.CategoryDao
import io.github.tanmayvaity.stash.core.database.entity.CategoryEntity
import io.github.tanmayvaity.stash.core.database.toModel
import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val dao: CategoryDao,
    private val clock: Clock,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun findByName(name: String): Category? = dao.getByName(name.trim())?.toModel()

    override suspend fun createCategory(name: String, colorIndex: Int, iconKey: String): Category {
        val entity = CategoryEntity(
            name = name.trim(),
            colorIndex = colorIndex,
            iconKey = iconKey,
            position = dao.nextPosition(),
            createdAt = clock.millis(),
        )
        return entity.copy(id = dao.insert(entity)).toModel()
    }
}
