package io.github.tanmayvaity.stash.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val defaults = UserSettings()
            fun Toggle.read(default: Boolean) = prefs[key] ?: default
            UserSettings(
                autoSort = Toggle.AutoSort.read(defaults.autoSort),
                // Was "Ask before sorting", the opposite: an old value is read inverted until changed.
                suggestCategory = prefs[Toggle.SuggestCategory.key] ?: prefs[OLD_ASK_BEFORE_SORTING]?.not() ?: defaults.suggestCategory,
                useOnDeviceAi = Toggle.UseOnDeviceAi.read(defaults.useOnDeviceAi),
                offerClipboardLinks = Toggle.OfferClipboardLinks.read(defaults.offerClipboardLinks),
                fetchPreviews = Toggle.FetchPreviews.read(defaults.fetchPreviews),
                removeTracking = Toggle.RemoveTracking.read(defaults.removeTracking),
                warnDuplicates = Toggle.WarnDuplicates.read(defaults.warnDuplicates),
                copyFormat = prefs[COPY_FORMAT]?.let { name -> CopyFormat.entries.find { it.name == name } } ?: defaults.copyFormat,
                includeCategory = Toggle.IncludeCategory.read(defaults.includeCategory),
                themeMode = prefs[THEME_MODE]?.let { name -> ThemeMode.entries.find { it.name == name } } ?: defaults.themeMode,
                colorStyle = prefs[COLOR_STYLE]?.let { name -> ColorStyle.entries.find { it.name == name } } ?: defaults.colorStyle,
                linkLayout = prefs[LINK_LAYOUT]?.let { name -> LinkLayout.entries.find { it.name == name } } ?: defaults.linkLayout,
                pinUnsorted = Toggle.PinUnsorted.read(defaults.pinUnsorted),
                openLinksIn = prefs[OPEN_LINKS_IN]?.let { name -> OpenLinksIn.entries.find { it.name == name } } ?: defaults.openLinksIn,
            )
        }
        .distinctUntilChanged()

    override suspend fun setToggle(toggle: Toggle, on: Boolean) {
        dataStore.edit {
            it[toggle.key] = on
            if (toggle == Toggle.SuggestCategory) it.remove(OLD_ASK_BEFORE_SORTING)
        }
    }

    override suspend fun setCopyFormat(format: CopyFormat) {
        dataStore.edit { it[COPY_FORMAT] = format.name }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setColorStyle(style: ColorStyle) {
        dataStore.edit { it[COLOR_STYLE] = style.name }
    }

    override suspend fun setLinkLayout(layout: LinkLayout) {
        dataStore.edit { it[LINK_LAYOUT] = layout.name }
    }

    override suspend fun setOpenLinksIn(where: OpenLinksIn) {
        dataStore.edit { it[OPEN_LINKS_IN] = where.name }
    }

    private val Toggle.key: Preferences.Key<Boolean>
        get() = booleanPreferencesKey(
            when (this) {
                Toggle.AutoSort -> "auto_sort"
                Toggle.SuggestCategory -> "suggest_category"
                Toggle.PinUnsorted -> "pin_unsorted"
                Toggle.UseOnDeviceAi -> "use_on_device_ai"
                Toggle.OfferClipboardLinks -> "offer_clipboard_links"
                Toggle.FetchPreviews -> "fetch_previews"
                Toggle.RemoveTracking -> "remove_tracking"
                Toggle.WarnDuplicates -> "warn_duplicates"
                Toggle.IncludeCategory -> "include_category"
            },
        )

    private companion object {
        val COPY_FORMAT = stringPreferencesKey("copy_format")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_STYLE = stringPreferencesKey("color_style")
        val LINK_LAYOUT = stringPreferencesKey("link_layout")
        val OPEN_LINKS_IN = stringPreferencesKey("open_links_in")
        val OLD_ASK_BEFORE_SORTING = booleanPreferencesKey("ask_before_sorting")
    }
}
