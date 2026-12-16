package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

sealed interface CreateCategoryResult {
    data class Created(val category: Category) : CreateCategoryResult
    data class AlreadyExists(val category: Category) : CreateCategoryResult
    data object BlankName : CreateCategoryResult
    data object TooLong : CreateCategoryResult
}

/**
 * Creates a category with the next palette colour, or the picked one ([colorIndex], and
 * [colorArgb] for a colour from the colour wheel). Names are trimmed and compared without
 * case, so "dev" finds the existing "Dev".
 */
class CreateCategoryUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(name: String, iconKey: String = DEFAULT_ICON, colorIndex: Int? = null, colorArgb: Int? = null): CreateCategoryResult {
        val clean = name.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return CreateCategoryResult.BlankName
        if (clean.length > MAX_LENGTH) return CreateCategoryResult.TooLong
        if (Category.isUnsortedName(clean)) return CreateCategoryResult.AlreadyExists(Category.unsorted())
        repository.findByName(clean)?.let { return CreateCategoryResult.AlreadyExists(it) }
        val color = colorIndex ?: repository.observeCategories().first().size
        return CreateCategoryResult.Created(repository.createCategory(clean, color, iconKey, colorArgb))
    }

    companion object {
        const val MAX_LENGTH = 24
        const val DEFAULT_ICON = "folder"
    }
}
