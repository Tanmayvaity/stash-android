package io.github.tanmayvaity.stash.feature.categories.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import javax.inject.Inject

/** Picks which categories show as filters on the home screen (from the home screen's chooser). */
class SetPinnedCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
    private val settings: SettingsRepository,
) {
    suspend operator fun invoke(ids: Set<Long>) {
        repository.setPinnedCategories(ids - Category.UNSORTED_ID)
        settings.setToggle(Toggle.PinUnsorted, Category.UNSORTED_ID in ids)
    }
}

/** Pins one category to the home screen, or takes it off (from the category's own actions). */
class SetCategoryPinnedUseCase @Inject constructor(
    private val repository: CategoryRepository,
    private val settings: SettingsRepository,
) {
    suspend operator fun invoke(id: Long, pinned: Boolean) =
        if (id == Category.UNSORTED_ID) settings.setToggle(Toggle.PinUnsorted, pinned) else repository.setPinned(id, pinned)
}
