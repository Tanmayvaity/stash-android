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

    private val ready = QuickSaveUiState(
        stage = QuickSaveStage.Ready(ai, autoSorted = true, alreadySaved = false),
        title = "A practical guide to KV-cache quantization",
        url = "https://blog.example.ai/kv-cache-quantization",
        domain = "blog.example.ai",
        categories = listOf(dev, ai),
    )

    @Test
    fun showsTheSuggestionAndSavesOnlyFromTheSaveButton() {
        var picked: Long? = null
        var confirmed = false
        var closed = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                QuickSaveSheetContent(
                    state = ready.copy(changing = true),
                    sourceLabel = "Shared from Chrome",
                    onClose = { closed = true },
                    onConfirm = { confirmed = true },
                    onOpenStash = {},
                    onToggleChange = {},
                    onCategoryPicked = { picked = it },
                )
            }
        }
        compose.onNodeWithText("Save to Stash").assertIsDisplayed()
        compose.onNodeWithText("Shared from Chrome").assertIsDisplayed()
        compose.onNodeWithText("blog.example.ai/kv-cache-quantization").assertIsDisplayed()
        compose.onNodeWithText("Goes into").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
        compose.onNodeWithText("Dev").performClick()
        assertEquals(dev.id, picked)
        compose.onNodeWithText("Save").performClick()
        assertEquals(true, confirmed)
        assertEquals(false, closed)
    }

    @Test
    fun alreadySavedLinkShowsDone() {
        compose.setContent {
            StashTheme(darkTheme = false) {
                QuickSaveSheetContent(
                    state = ready.copy(stage = QuickSaveStage.Ready(dev, autoSorted = false, alreadySaved = true)),
                    sourceLabel = "Shared from Chrome",
                    onClose = {},
                    onConfirm = {},
                    onOpenStash = {},
                    onToggleChange = {},
                    onCategoryPicked = {},
                )
            }
        }
        compose.onNodeWithText("Already in Stash").assertIsDisplayed()
        compose.onNodeWithText("Saved in").assertIsDisplayed()
        compose.onNodeWithText("Done").assertIsDisplayed()
    }

    @Test
    fun showsSortingState() {
        compose.setContent {
            StashTheme(darkTheme = false) {
                QuickSaveSheetContent(QuickSaveUiState(), "Shared from another app", {}, {}, {}, {}, {})
            }
        }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Save to Stash").assertIsDisplayed()
        compose.onNodeWithText("Finding the right category…").assertIsDisplayed()
    }
}
