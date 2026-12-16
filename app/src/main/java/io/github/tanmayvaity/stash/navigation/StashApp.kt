package io.github.tanmayvaity.stash.navigation

import io.github.tanmayvaity.stash.feature.browser.presentation.BrowserRoute as BrowserScreenRoute
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.DismissableSnackbar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.tanmayvaity.stash.feature.categories.presentation.CategoriesRoute as CategoriesScreenRoute
import io.github.tanmayvaity.stash.feature.links.presentation.LinksNavigation
import io.github.tanmayvaity.stash.feature.categories.presentation.detail.CategoryLinksRoute as CategoryLinksScreenRoute
import io.github.tanmayvaity.stash.feature.save.presentation.SaveRoute as SaveScreenRoute
import io.github.tanmayvaity.stash.feature.settings.presentation.SettingsRoute as SettingsScreenRoute
import io.github.tanmayvaity.stash.feature.links.presentation.LinksRoute as LinksScreenRoute

/** Root composable: bottom bar plus a Navigation 3 back stack of the app's screens. */
@Composable
fun StashApp(
    startRoute: NavKey? = null,
    pendingSaveUrl: String? = null,
    onPendingSaveUrlHandled: () -> Unit = {},
) {
    val backStack = rememberNavBackStack(*listOfNotNull<NavKey>(LinksRoute, startRoute).toTypedArray())
    // A link handed over from outside (Share → Stash → Open Stash): open it on the Save screen,
    // on top of whatever is showing, so Back returns there.
    LaunchedEffect(pendingSaveUrl) {
        if (pendingSaveUrl != null) {
            backStack.push(SaveRoute(pendingSaveUrl))
            onPendingSaveUrlHandled()
        }
    }
    val currentTab = backStack.currentTopLevel()
    val snackbars = remember { SnackbarHostState() }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbars) {
        Scaffold(
            snackbarHost = {
                // Keep confirmations clear of the Save link button on the links screen.
                val lift = if (currentTab == TopLevelDestination.Links) 80.dp else 0.dp
                SnackbarHost(snackbars, Modifier.padding(bottom = lift)) { data -> DismissableSnackbar(data) }
            },
            bottomBar = {
                if (currentTab != null) {
                    StashNavigationBar(current = currentTab, onSelect = backStack::selectTopLevel)
                }
            },
        ) { padding ->
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.pop() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<LinksRoute> {
                        LinksScreenRoute(
                            navigation = LinksNavigation(
                                onSaveLink = { backStack.push(SaveRoute()) },
                                onSaveUrl = { url -> backStack.push(SaveRoute(url)) },
                                onOpenInBrowser = { url -> backStack.push(BrowserRoute(url)) },
                            ),
                            contentPadding = padding,
                        )
                    }
                    entry<CategoriesRoute> { route ->
                        CategoriesScreenRoute(
                            scrollToSiteRules = route.scrollToSiteRules,
                            onOpenCategory = { id -> backStack.push(CategoryLinksRoute(id)) },
                            contentPadding = padding,
                        )
                    }
                    entry<SettingsRoute> {
                        SettingsScreenRoute(
                            onOpenCategories = { backStack.openSiteRules() },
                            contentPadding = padding,
                        )
                    }
                    entry<CategoryLinksRoute> { route ->
                        CategoryLinksScreenRoute(
                            categoryId = route.categoryId,
                            onBack = { backStack.pop() },
                            onOpenInBrowser = { url -> backStack.push(BrowserRoute(url)) },
                            contentPadding = padding,
                        )
                    }
                    entry<BrowserRoute> { route ->
                        BrowserScreenRoute(url = route.url, onClose = { backStack.pop() })
                    }
                    entry<SaveRoute> { route ->
                        SaveScreenRoute(
                            initialUrl = route.url,
                            onDone = { backStack.pop() },
                            contentPadding = padding,
                        )
                    }
                },
            )
        }
    }
}
