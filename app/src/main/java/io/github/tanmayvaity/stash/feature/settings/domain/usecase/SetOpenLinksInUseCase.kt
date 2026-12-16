package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import javax.inject.Inject

/** Remembers where tapped links open. */
class SetOpenLinksInUseCase @Inject constructor(private val settings: SettingsRepository) {
    suspend operator fun invoke(where: OpenLinksIn) = settings.setOpenLinksIn(where)
}
