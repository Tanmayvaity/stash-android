package io.github.tanmayvaity.stash.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LinksRoute : NavKey

/** The Categories tab; [scrollToSiteRules] opens it scrolled down to the site rules. */
@Serializable data class CategoriesRoute(val scrollToSiteRules: Boolean = false) : NavKey

@Serializable data object SettingsRoute : NavKey

/** One category's screen: its links, site rules and actions. */
@Serializable data class CategoryLinksRoute(val categoryId: Long) : NavKey

/** Save a link screen, optionally prefilled with [url]. */
@Serializable data class SaveRoute(val url: String? = null) : NavKey

/** Stash's own browser, showing [url]. */
@Serializable data class BrowserRoute(val url: String) : NavKey

/** The three destinations in the bottom bar. Links is the start destination. */
enum class TopLevelDestination(val route: NavKey) {
    Links(LinksRoute),
    Categories(CategoriesRoute()),
    Settings(SettingsRoute),
}
