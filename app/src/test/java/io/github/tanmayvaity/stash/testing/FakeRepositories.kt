package io.github.tanmayvaity.stash.testing

import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.core.model.Link
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeLinkRepository(initial: List<Link> = emptyList()) : LinkRepository {
    val links = MutableStateFlow(initial)

    override fun observeLinks(): Flow<List<Link>> = links.map { list -> list.sortedByDescending { it.savedAt } }
    override fun observeLinkCount(): Flow<Int> = links.map { it.size }
    override suspend fun getLink(id: Long): Link? = links.value.find { it.id == id }
    override suspend fun deleteLink(id: Long) { links.value = links.value.filterNot { it.id == id } }
    override suspend fun deleteAllLinks() { links.value = emptyList() }
}

class FakeCategoryRepository(initial: List<Category> = listOf(TestData.dev, TestData.ai)) : CategoryRepository {
    val categories = MutableStateFlow(initial)

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun findByName(name: String): Category? =
        categories.value.find { it.name.equals(name.trim(), ignoreCase = true) }

    override suspend fun createCategory(name: String, colorIndex: Int, iconKey: String): Category {
        val created = Category((categories.value.maxOfOrNull { it.id } ?: 0) + 1, name, colorIndex, iconKey)
        categories.value = categories.value + created
        return created
    }
}
