package io.github.tanmayvaity.stash.feature.quicksave.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class QuickSaveSheetTest {
    @get:Rule val compose = createComposeRule()

    private val saved = QuickSaveUiState(
        stage = QuickSaveStage.Saved(ai, autoSorted = true, alreadySaved = false),
        title = "A practical guide to KV-cache quantization",
        url = "https://blog.example.ai/kv-cache-quantization",
        domain = "blog.example.ai",
        categories = listOf(dev, ai),
    )

    @Test
    fun showsSavedStateAndPicksCategory() {
        var picked: Long? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                QuickSaveSheetContent(saved.copy(changing = true), "Shared from Chrome", {}, {}, {}, { picked = it })
            }
        }
        compose.onNodeWithText("Saved to Stash").assertIsDisplayed()
        compose.onNodeWithText("Shared from Chrome").assertIsDisplayed()
        compose.onNodeWithText("blog.example.ai/kv-cache-quantization").assertIsDisplayed()
        compose.onNodeWithText("Sorted into").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
        compose.onNodeWithText("Dev").performClick()
        assertEquals(dev.id, picked)
    }

    @Test
    fun showsSortingState() {
        compose.setContent {
            StashTheme(darkTheme = false) {
                QuickSaveSheetContent(QuickSaveUiState(), "Shared from another app", {}, {}, {}, {})
            }
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Saving to Stash…").assertIsDisplayed()
        compose.onNodeWithText("Finding the right category…").assertIsDisplayed()
    }
}
