package io.github.tanmayvaity.stash.feature.settings.domain

import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setToggle(toggle: Toggle, on: Boolean)

    suspend fun setCopyFormat(format: CopyFormat)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setColorStyle(style: ColorStyle)

    suspend fun setLinkLayout(layout: LinkLayout)

    suspend fun setOpenLinksIn(where: OpenLinksIn)
}
