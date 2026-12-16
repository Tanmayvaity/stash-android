package io.github.tanmayvaity.stash.feature.categories.presentation

import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.core.domain.model.SiteRule
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.videos
import org.junit.Assert.assertEquals
import androidx.compose.ui.test.performTextInput
import io.github.tanmayvaity.stash.core.domain.model.Category
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class CategoriesScreenTest {
    @get:Rule val compose = createComposeRule()

    private val state = CategoriesUiState(
        categories = listOf(CategoryWithCount(dev, 2), CategoryWithCount(ai, 1), CategoryWithCount(videos, 0)),
        rules = listOf(SiteRule(1, "youtube.com", videos)),
        totalLinks = 3,
    )

    @Test
    fun searchFiltersALongGridByName() {
        val many = listOf("Dev", "AI", "Design", "Videos", "Reading", "Shopping", "Recipes")
            .mapIndexed { i, name -> CategoryWithCount(Category(i + 10L, name, i, "folder"), 0) }
        compose.setContent { StashTheme(darkTheme = false) { CategoriesScreen(state.copy(categories = many), CategoriesActions()) } }
        compose.onNodeWithContentDescription("Search categories").performTextInput("rec")
        compose.onNodeWithText("Recipes").assertExists()
        compose.onNodeWithText("Shopping").assertDoesNotExist()
    }

    @Test
    fun shortGridHasNoSearch() {
        compose.setContent { StashTheme(darkTheme = false) { CategoriesScreen(state, CategoriesActions()) } }
        compose.onNodeWithContentDescription("Search categories").assertDoesNotExist()
    }

    @Test
    fun rendersGridAndRules() {
        compose.setContent { StashTheme(darkTheme = false) { CategoriesScreen(state, CategoriesActions()) } }
        compose.onNodeWithText("3 categories · 3 links").assertIsDisplayed()
        compose.onNodeWithText("Your categories").assertIsDisplayed()
        compose.onNodeWithText("2 links").assertIsDisplayed()
        compose.onNodeWithText("New category").assertIsDisplayed()
        compose.onNodeWithText("youtube.com").assertIsDisplayed()
        compose.onNodeWithText("Add a site rule").assertIsDisplayed()
    }

    @Test
    fun cardOpensActionsAndRemovesRules() {
        var shown: Long? = null
        var removed: Long? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                CategoriesScreen(state, CategoriesActions(onShowLinks = { shown = it }, onDeleteRule = { removed = it }))
            }
        }
        compose.onNodeWithContentDescription("Remove rule for youtube.com").performClick()
        compose.onNodeWithText("AI").performTouchInput { longClick() }
        compose.onNodeWithText("Show links").performClick()
        compose.waitForIdle()
        assertEquals(1L, removed)
        assertEquals(ai.id, shown)
    }

    @Test
    fun actionsSheetShowsCountsAndPrefillsTheSiteRule() {
        compose.setContent { StashTheme(darkTheme = false) { CategoriesScreen(state, CategoriesActions()) } }
        compose.onAllNodesWithText("Videos")[0].performTouchInput { longClick() }
        compose.onNodeWithText("0 links · 1 site rule").assertIsDisplayed()
        compose.onNodeWithText("Delete category").assertIsDisplayed()
        compose.onNodeWithText("Always save a site's links here").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Add rule").assertIsDisplayed()
        compose.onNode(hasText("Videos") and isToggleable()).assertIsOn()
    }

    @Test
    fun tappingACardShowsItsLinks() {
        var shown: Long? = null
        compose.setContent {
            StashTheme(darkTheme = false) { CategoriesScreen(state, CategoriesActions(onShowLinks = { shown = it })) }
        }
        compose.onNodeWithText("Dev").performClick()
        assertEquals(dev.id, shown)
        compose.onNodeWithText("Show links").assertDoesNotExist()
    }

    @Test
    fun unsortedOffersOnlyOpenAndPin() {
        val withUnsorted = state.copy(categories = state.categories + CategoryWithCount(Category.unsorted(), 5))
        compose.setContent { StashTheme(darkTheme = false) { CategoriesScreen(withUnsorted, CategoriesActions()) } }
        compose.onNodeWithText("Unsorted").performScrollTo().performTouchInput { longClick() }
        compose.onNodeWithText("Show links").assertIsDisplayed()
        compose.onNodeWithText("Show on home").assertIsDisplayed()
        compose.onNodeWithText("Unsorted can't be edited or deleted", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Edit").assertDoesNotExist()
        compose.onNodeWithText("Add a site rule").assertExists() // the list's own button, not the sheet's
        compose.onNodeWithText("Always save a site's links here").assertDoesNotExist()
        compose.onNodeWithText("Delete category").assertDoesNotExist()
    }
}
