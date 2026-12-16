package io.github.tanmayvaity.stash.feature.browser.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BrowserScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun topBarShowsThePageAndTheMenuActs() {
        val done = mutableListOf<String>()
        var state by mutableStateOf(BrowserUiState("https://www.theverge.com/a", progress = 30))
        compose.setContent {
            StashTheme(darkTheme = false) {
                BrowserScreen(
                    state = state,
                    actions = BrowserActions(
                        onClose = { done += "close" },
                        onOpenInBrowser = { done += "browser" },
                        onCopyLink = { done += "copy" },
                        onShare = { done += "share" },
                    ),
                ) { modifier -> Box(modifier.testTag("page")) }
            }
        }
        compose.onNodeWithTag("page").assertIsDisplayed()
        compose.onNodeWithTag("browser_progress").assertIsDisplayed()
        compose.onNodeWithText("theverge.com").assertIsDisplayed()

        state = state.copy(title = "The Verge", progress = 100)
        compose.onNodeWithText("The Verge").assertIsDisplayed()
        compose.onNodeWithText("theverge.com").assertIsDisplayed()
        compose.onNodeWithTag("browser_progress").assertDoesNotExist()

        listOf("Open in browser", "Copy link", "Share").forEach { item ->
            compose.onNodeWithContentDescription("More options").performClick()
            compose.onNodeWithText(item).performClick()
        }
        compose.onNodeWithContentDescription("Close").performClick()
        assertEquals(listOf("browser", "copy", "share", "close"), done)
    }
}
