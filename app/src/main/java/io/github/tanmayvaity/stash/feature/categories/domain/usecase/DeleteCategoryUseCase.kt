package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import javax.inject.Inject

/** Deletes a category. Its links move to Unsorted and its site rules go away. Unsorted stays. */
class DeleteCategoryUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long) {
        if (id != Category.UNSORTED_ID) repository.deleteCategory(id)
    }
}
