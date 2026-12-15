package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveOptions
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Current save options from the user's settings. */
class GetSaveOptionsUseCase @Inject constructor(private val settings: SettingsRepository) {
    suspend operator fun invoke(): SaveOptions = settings.settings.first().let {
        SaveOptions(
            autoSort = it.autoSort,
            fetchPreviews = it.fetchPreviews,
            removeTracking = it.removeTracking,
            warnDuplicates = it.warnDuplicates,
        )
    }
}
