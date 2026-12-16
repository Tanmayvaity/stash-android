package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import javax.inject.Inject

/** Remembers which way the home screen lists links. */
class SetLinkLayoutUseCase @Inject constructor(private val settings: SettingsRepository) {
    suspend operator fun invoke(layout: LinkLayout) = settings.setLinkLayout(layout)
}
