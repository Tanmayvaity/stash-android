package io.github.tanmayvaity.stash.core.designsystem.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class StashActionSheetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun confirmRunsAfterTheSheetHides() {
        var confirmed = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                StashActionSheet(
                    title = "Delete all links?",
                    supportingText = "This can't be undone.",
                    onDismiss = {},
                    confirmLabel = "Delete all",
                    onConfirm = { confirmed = true },
                    destructive = true,
                )
            }
        }
        compose.onNodeWithText("Delete all links?").assertIsDisplayed()
        compose.onNodeWithText("This can't be undone.").assertIsDisplayed()
        compose.onNodeWithText("Delete all").performClick()
        compose.waitForIdle()
        assertTrue(confirmed)
    }

    @Test
    fun cancelDismisses() {
        var dismissed = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                StashActionSheet(title = "Export links as", onDismiss = { dismissed = true })
            }
        }
        compose.onNodeWithText("Cancel").performClick()
        compose.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun categoryNameSheetNeedsANameBeforeConfirming() {
        var created: String? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                CategoryNameSheet(title = "New category", confirmLabel = "Create", onConfirm = { created = it }, onDismiss = {})
            }
        }
        compose.onNodeWithText("Create").assertIsNotEnabled()
        compose.onNodeWithText("Name").performTextInput("Recipes")
        compose.onNodeWithText("Create").performClick()
        compose.waitForIdle()
        assertEquals("Recipes", created)
    }
}
