package io.github.tanmayvaity.stash.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LinksRoute : NavKey

@Serializable data object CategoriesRoute : NavKey

@Serializable data object SettingsRoute : NavKey

/** One category's screen: its links, site rules and actions. */
@Serializable data class CategoryLinksRoute(val categoryId: Long) : NavKey

/** Save a link screen, optionally prefilled with [url]. */
@Serializable data class SaveRoute(val url: String? = null) : NavKey

/** The three destinations in the bottom bar. Links is the start destination. */
enum class TopLevelDestination(val route: NavKey) {
    Links(LinksRoute),
    Categories(CategoriesRoute),
    Settings(SettingsRoute),
}
