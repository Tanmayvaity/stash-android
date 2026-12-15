package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import javax.inject.Inject

/** Deletes a category. Its links move to Unsorted and its site rules go away. */
class DeleteCategoryUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteCategory(id)
}
