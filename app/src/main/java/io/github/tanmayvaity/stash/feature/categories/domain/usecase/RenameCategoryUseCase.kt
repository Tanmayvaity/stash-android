package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import javax.inject.Inject

sealed interface RenameResult {
    data object Renamed : RenameResult
    data object BlankName : RenameResult
    data object TooLong : RenameResult
    data object NameTaken : RenameResult
    /** Unsorted can't be renamed or recoloured. */
    data object Unchangeable : RenameResult
}

/**
 * Renames a category and, when [colorIndex] is given, changes its colour too: the palette colour,
 * or the colour-wheel colour [colorArgb] when set (null goes back to the palette colour).
 */
class RenameCategoryUseCase @Inject constructor(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long, name: String, colorIndex: Int? = null, colorArgb: Int? = null): RenameResult {
        if (id == Category.UNSORTED_ID) return RenameResult.Unchangeable
        val clean = name.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return RenameResult.BlankName
        if (Category.isUnsortedName(clean)) return RenameResult.NameTaken
        if (clean.length > CreateCategoryUseCase.MAX_LENGTH) return RenameResult.TooLong
        val existing = repository.findByName(clean)
        if (existing != null && existing.id != id) return RenameResult.NameTaken
        repository.renameCategory(id, clean)
        if (colorIndex != null) repository.setCategoryColor(id, colorIndex, colorArgb)
        return RenameResult.Renamed
    }
}
