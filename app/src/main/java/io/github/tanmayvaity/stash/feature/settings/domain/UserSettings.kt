package io.github.tanmayvaity.stash.feature.settings.domain

import io.github.tanmayvaity.stash.core.domain.model.CopyFormat

/** Everything the user can switch in Settings, with the mockup's defaults. */
data class UserSettings(
    val autoSort: Boolean = true,
    /** Pre-select the auto-sort suggestion when saving; off means the user always picks. */
    val suggestCategory: Boolean = true,
    val useOnDeviceAi: Boolean = true,
    val offerClipboardLinks: Boolean = true,
    val fetchPreviews: Boolean = true,
    val removeTracking: Boolean = true,
    val warnDuplicates: Boolean = true,
    val copyFormat: CopyFormat = CopyFormat.Url,
    val includeCategory: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.System,
    val colorStyle: ColorStyle = ColorStyle.Stash,
    val linkLayout: LinkLayout = LinkLayout.Cards,
    val openLinksIn: OpenLinksIn = OpenLinksIn.DefaultApp,
    val pinUnsorted: Boolean = false,
)

/** How the home screen lists links: roomy cards with actions, or one compact line each. */
/** Where a tapped link opens: the phone's own app for it (usually the browser), or inside Stash. */
enum class OpenLinksIn { DefaultApp, InAppBrowser }

enum class LinkLayout { Cards, Compact, Plain, Previews }

/** Whether the app follows the phone's dark theme setting or always uses light or dark. */
enum class ThemeMode { System, Light, Dark }

/** Where the app's base colours come from: Stash's monochrome look, or the wallpaper (Material You). */
enum class ColorStyle { Stash, Wallpaper, Gruvbox }

/** How the app looks: light or dark, and which base colours. */
data class Appearance(val themeMode: ThemeMode = ThemeMode.System, val colorStyle: ColorStyle = ColorStyle.Stash)

/** The on/off settings, so screens and storage can treat them uniformly. */
enum class Toggle {
    AutoSort,
    SuggestCategory,
    /** Unsorted shows as a filter on the home screen (it has no row to keep this on). */
    PinUnsorted,
    UseOnDeviceAi,
    OfferClipboardLinks,
    FetchPreviews,
    RemoveTracking,
    WarnDuplicates,
    IncludeCategory,
}

fun UserSettings.isOn(toggle: Toggle): Boolean = when (toggle) {
    Toggle.AutoSort -> autoSort
    Toggle.SuggestCategory -> suggestCategory
    Toggle.PinUnsorted -> pinUnsorted
    Toggle.UseOnDeviceAi -> useOnDeviceAi
    Toggle.OfferClipboardLinks -> offerClipboardLinks
    Toggle.FetchPreviews -> fetchPreviews
    Toggle.RemoveTracking -> removeTracking
    Toggle.WarnDuplicates -> warnDuplicates
    Toggle.IncludeCategory -> includeCategory
}
