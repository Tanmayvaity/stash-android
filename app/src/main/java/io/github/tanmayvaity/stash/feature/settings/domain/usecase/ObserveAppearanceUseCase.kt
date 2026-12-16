package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.settings.domain.Appearance
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** The theme and colours the user picked in Settings, emitting again only when they change. */
class ObserveAppearanceUseCase @Inject constructor(private val settings: SettingsRepository) {
    operator fun invoke(): Flow<Appearance> =
        settings.settings.map { Appearance(it.themeMode, it.colorStyle) }.distinctUntilChanged()
}
