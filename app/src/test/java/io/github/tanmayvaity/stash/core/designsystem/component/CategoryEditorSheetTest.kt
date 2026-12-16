package io.github.tanmayvaity.stash.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class CategoryEditorSheetTest {
    @get:Rule val compose = createComposeRule()

    private var result: Pair<String, Int>? = null

    private fun show(initialName: String = "", initialColorIndex: Int = 2) {
        compose.setContent {
            StashTheme(darkTheme = false) {
                CategoryEditorSheet(
                    title = "New category",
                    confirmLabel = "Create",
                    initialName = initialName,
                    initialColorIndex = initialColorIndex,
                    onConfirm = { name, color -> result = name to color },
                    onDismiss = {},
                )
            }
        }
    }

    @Test
    fun needsANameAndStartsOnTheSuggestedColour() {
        show(initialColorIndex = 8) // wraps to Orange (index 2)
        compose.onNodeWithText("Create").assertIsNotEnabled()
        compose.onNodeWithText("Category name").assertIsDisplayed()
        compose.onNodeWithContentDescription("Orange, selected").assertIsSelected()
        compose.onNodeWithText("Name").performTextInput("Recipes")
        compose.onNodeWithText("Create").performClick()
        compose.waitForIdle()
        assertEquals("Recipes" to 2, result)
    }

    @Test
    fun pickingASwatchChangesTheColour() {
        show(initialName = "Recipes")
        compose.onNodeWithContentDescription("Green").performClick()
        compose.onNodeWithContentDescription("Green, selected").assertIsSelected()
        compose.onNodeWithText("Create").performClick()
        compose.waitForIdle()
        assertEquals("Recipes" to 4, result)
    }
}
