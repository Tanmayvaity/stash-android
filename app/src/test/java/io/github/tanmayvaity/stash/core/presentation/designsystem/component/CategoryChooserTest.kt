package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class CategoryChooserTest {
    @get:Rule val compose = createComposeRule()

    private val many = listOf("Dev", "AI", "Design", "Videos", "Reading", "Shopping", "Recipes", "Travel", "Music")
        .mapIndexed { i, name -> Category(i + 1L, name, i, "folder", pinned = name == "Music") }

    @Test
    fun filterMatchesAnyPartOfTheNameIgnoringCase() {
        assertEquals(listOf("Recipes"), filterCategories(many, " CIP ").map { it.name })
        assertEquals(many, filterCategories(many, ""))
    }

    @Test
    fun collapsedListPutsPinnedFirstAndKeepsTheSelectedOne() {
        val shown = collapsedCategories(many, selectedId = 8L, count = 4)
        assertEquals(listOf("Music", "Dev", "AI", "Travel"), shown.map { it.name })
    }

    @Test
    fun collapsesExpandsAndSearches() {
        var picked: Long? = null
        var creating = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                CategoryChooser(many, selectedId = null, onPick = { picked = it }, onNewCategory = { creating = true })
            }
        }
        compose.onNodeWithText("Travel").assertDoesNotExist()
        compose.onNodeWithText("New category").performClick()
        assertTrue(creating)

        compose.onNodeWithText("Show all 9").performClick()
        compose.onNodeWithText("Travel").assertExists()
        compose.onNodeWithContentDescription("Search categories").performTextInput("trav")
        compose.onNodeWithText("Dev").assertDoesNotExist()
        compose.onNodeWithText("Travel").performClick()
        assertEquals(8L, picked)

        compose.onNodeWithText("Show fewer").performClick()
        compose.onNodeWithContentDescription("Search categories").assertDoesNotExist()
        compose.onNodeWithText("Dev").assertExists()
    }

    @Test
    fun shortListsShowEverythingWithoutAToggle() {
        compose.setContent {
            StashTheme(darkTheme = false) { CategoryChooser(many.take(3), null, {}, {}) }
        }
        compose.onNodeWithText("Design").assertExists()
        compose.onNodeWithText("Show all 3").assertDoesNotExist()
    }
}
