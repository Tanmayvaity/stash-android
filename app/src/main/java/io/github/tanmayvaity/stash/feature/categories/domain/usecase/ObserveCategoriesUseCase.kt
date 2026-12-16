package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** The categories the user picks from and filters by: their own, then Unsorted. */
class ObserveCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
    private val settings: SettingsRepository,
) {
    operator fun invoke(): Flow<List<Category>> =
        combine(repository.observeCategories(), unsortedPinned()) { categories, pinned ->
            categories + Category.unsorted(pinned)
        }

    /** The same list with how many links each holds, for the Categories tab. */
    fun withCounts(): Flow<List<CategoryWithCount>> = combine(
        repository.observeCategoriesWithCounts(),
        repository.observeUnsortedCount(),
        unsortedPinned(),
    ) { categories, unsorted, pinned -> categories + CategoryWithCount(Category.unsorted(pinned), unsorted) }

    private fun unsortedPinned(): Flow<Boolean> = settings.settings.map { it.pinUnsorted }.distinctUntilChanged()
}
