package io.github.tanmayvaity.stash.feature.settings.domain

import io.github.tanmayvaity.stash.core.model.CopyFormat

/** Everything the user can switch in Settings, with the mockup's defaults. */
data class UserSettings(
    val autoSort: Boolean = true,
    val askBeforeSorting: Boolean = false,
    val useOnDeviceAi: Boolean = true,
    val offerClipboardLinks: Boolean = true,
    val fetchPreviews: Boolean = true,
    val removeTracking: Boolean = true,
    val warnDuplicates: Boolean = true,
    val copyFormat: CopyFormat = CopyFormat.Url,
    val includeCategory: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
)

/** Whether the app follows the phone's dark theme setting or always uses light or dark. */
enum class ThemeMode { System, Light, Dark }

/** The on/off settings, so screens and storage can treat them uniformly. */
enum class Toggle {
    AutoSort,
    AskBeforeSorting,
    UseOnDeviceAi,
    OfferClipboardLinks,
    FetchPreviews,
    RemoveTracking,
    WarnDuplicates,
    IncludeCategory,
}

fun UserSettings.isOn(toggle: Toggle): Boolean = when (toggle) {
    Toggle.AutoSort -> autoSort
    Toggle.AskBeforeSorting -> askBeforeSorting
    Toggle.UseOnDeviceAi -> useOnDeviceAi
    Toggle.OfferClipboardLinks -> offerClipboardLinks
    Toggle.FetchPreviews -> fetchPreviews
    Toggle.RemoveTracking -> removeTracking
    Toggle.WarnDuplicates -> warnDuplicates
    Toggle.IncludeCategory -> includeCategory
}
