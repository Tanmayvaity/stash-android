package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import javax.inject.Inject

/** Picks which categories show as filters on the home screen (from the home screen's chooser). */
class SetPinnedCategoriesUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(ids: Set<Long>) = repository.setPinnedCategories(ids)
}

/** Pins one category to the home screen, or takes it off (from the category's own actions). */
class SetCategoryPinnedUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long, pinned: Boolean) = repository.setPinned(id, pinned)
}
