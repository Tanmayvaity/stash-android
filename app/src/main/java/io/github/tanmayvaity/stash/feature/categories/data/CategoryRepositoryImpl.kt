package io.github.tanmayvaity.stash.feature.categories.data

import io.github.tanmayvaity.stash.core.database.dao.CategoryDao
import io.github.tanmayvaity.stash.core.database.toModel
import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(private val dao: CategoryDao) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }
}
