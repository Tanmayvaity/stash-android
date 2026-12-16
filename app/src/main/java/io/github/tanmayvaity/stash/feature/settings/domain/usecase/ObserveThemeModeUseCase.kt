package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** The theme the user picked in Settings, emitting again only when it changes. */
class ObserveThemeModeUseCase @Inject constructor(private val settings: SettingsRepository) {
    operator fun invoke(): Flow<ThemeMode> = settings.settings.map { it.themeMode }.distinctUntilChanged()
}
