package io.github.tanmayvaity.stash.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import io.github.tanmayvaity.stash.core.designsystem.util.LocalSnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.tanmayvaity.stash.core.designsystem.component.LargeScreenHeader
import io.github.tanmayvaity.stash.feature.categories.presentation.CategoriesRoute as CategoriesScreenRoute
import io.github.tanmayvaity.stash.feature.links.presentation.LinksNavigation
import io.github.tanmayvaity.stash.feature.save.presentation.SaveRoute as SaveScreenRoute
import io.github.tanmayvaity.stash.feature.links.presentation.LinksRoute as LinksScreenRoute

/** Root composable: bottom bar plus a Navigation 3 back stack of the app's screens. */
@Composable
fun StashApp(startRoute: NavKey? = null) {
    val backStack = rememberNavBackStack(*listOfNotNull<NavKey>(LinksRoute, startRoute).toTypedArray())
    val currentTab = backStack.currentTopLevel()
    val snackbars = remember { SnackbarHostState() }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbars) {
        Scaffold(
            snackbarHost = {
                // Keep confirmations clear of the Save link button on the links screen.
                val lift = if (currentTab == TopLevelDestination.Links) 80.dp else 0.dp
                SnackbarHost(snackbars, Modifier.padding(bottom = lift))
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
                                onOpenSettings = { backStack.selectTopLevel(TopLevelDestination.Settings) },
                                onManageCategories = { backStack.selectTopLevel(TopLevelDestination.Categories) },
                            ),
                            contentPadding = padding,
                        )
                    }
                    entry<CategoriesRoute> {
                        CategoriesScreenRoute(
                            onBack = { backStack.pop() },
                            onShowLinks = { backStack.selectTopLevel(TopLevelDestination.Links) },
                            contentPadding = padding,
                        )
                    }
                    entry<SettingsRoute> {
                        PlaceholderScreen("Settings", padding) { backStack.pop() }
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

@Composable
private fun PlaceholderScreen(title: String, padding: PaddingValues, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(padding)) {
        LargeScreenHeader(title = title, onBack = onBack)
        Text(
            "Coming soon",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
    }
}
