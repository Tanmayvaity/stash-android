package io.github.tanmayvaity.stash.feature.save.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class SaveScreenTest {
    @get:Rule val compose = createComposeRule()

    private val ready = SaveUiState(
        input = "https://blog.example.dev/kv-store-in-rust-part-1",
        pasted = true,
        status = LookupStatus.Ready,
        preview = PreviewUi("blog.example.dev", "Build a key-value store in Rust, part 1", "An append-only log.", 12, true),
        categories = listOf(dev, ai),
        suggestion = SuggestionUi(dev, MatchStrength.Strong, "Matched from the site and words like “Rust”.", false),
        selectedCategoryId = dev.id,
        tags = listOf("rust", "databases"),
    )

    private fun show(state: SaveUiState, onCategory: (Long) -> Unit = {}, onRemoveTag: (String) -> Unit = {}) {
        compose.setContent {
            StashTheme(darkTheme = false) {
                SaveScreen(state, {}, {}, {}, onCategory, { _, _, _ -> }, onRemoveTag, {})
            }
        }
    }

    @Test
    fun rendersMockupSections() {
        show(ready)
        compose.onNodeWithText("Save a link").assertIsDisplayed()
        compose.onNodeWithText("Pasted from clipboard · preview fetched").assertIsDisplayed()
        compose.onNodeWithText("12 min read").assertIsDisplayed()
        compose.onNodeWithText("Suggested · strong match").assertIsDisplayed()
        compose.onNodeWithText("Or move it to").assertIsDisplayed()
        compose.onNodeWithText("#rust").assertIsDisplayed()
        compose.onNodeWithText("Save to Dev").assertIsDisplayed()
    }

    @Test
    fun forwardsCategoryAndTagActions() {
        var picked: Long? = null
        var removed: String? = null
        show(ready, onCategory = { picked = it }, onRemoveTag = { removed = it })
        compose.onNodeWithText("AI").performClick()
        compose.onNodeWithContentDescription("Remove tag databases").performClick()
        assertEquals(ai.id, picked)
        assertEquals("databases", removed)
    }

    @Test
    fun duplicateDisablesSave() {
        show(ready.copy(duplicateOf = "Dev"))
        compose.onNodeWithText("Already saved in Dev").assertIsDisplayed()
        compose.onNodeWithText("Already saved").assertIsNotEnabled()
    }
}
