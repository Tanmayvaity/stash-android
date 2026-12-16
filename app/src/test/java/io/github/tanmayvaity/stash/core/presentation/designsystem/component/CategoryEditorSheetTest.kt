package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE) // the colour wheel draws into bitmaps
class CategoryEditorSheetTest {
    @get:Rule val compose = createComposeRule()

    private data class Result(val name: String, val index: Int, val argb: Int?)

    private var result: Result? = null

    private fun show(initialName: String = "", initialColorIndex: Int = 2, initialColorArgb: Int? = null) {
        compose.setContent {
            StashTheme(darkTheme = false) {
                CategoryEditorSheet(
                    title = "New category",
                    confirmLabel = "Create",
                    initialName = initialName,
                    initialColorIndex = initialColorIndex,
                    initialColorArgb = initialColorArgb,
                    onConfirm = { name, index, argb -> result = Result(name, index, argb) },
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
        compose.onNodeWithText("Create").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(Result("Recipes", 2, null), result)
    }

    @Test
    fun pickingASwatchChangesTheColour() {
        show(initialName = "Recipes")
        compose.onNodeWithContentDescription("Green").performClick()
        compose.onNodeWithContentDescription("Green, selected").assertIsSelected()
        compose.onNodeWithText("Create").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(Result("Recipes", 4, null), result)
    }

    @Test
    fun tappingTheWheelPicksACustomColour() {
        show(initialName = "Recipes")
        compose.onNodeWithContentDescription("Colour wheel. Drag to pick a colour.")
            .performScrollTo()
            .performTouchInput { click(center + Offset(width * 0.3f, 0f)) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Orange").assertIsDisplayed() // no swatch selected now
        compose.onNodeWithText("Create").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("Recipes", result?.name)
        assertNotNull(result?.argb)
    }
}
