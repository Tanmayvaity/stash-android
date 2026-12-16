package io.github.tanmayvaity.stash.feature.save.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class LinkFieldTest {
    @get:Rule val compose = createComposeRule()

    private var text by mutableStateOf("")
    private var pastes = 0

    private fun show(initial: String = "", status: String? = null) {
        text = initial
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinkField(
                    value = text,
                    onValueChange = { text = it },
                    onPaste = { pastes++ },
                    status = status,
                    statusIsError = false,
                    statusIsSuccess = false,
                )
            }
        }
    }

    @Test
    fun typingForwardsTheText() {
        show()
        compose.onNodeWithContentDescription("Link").performTextInput("https://example.com")
        compose.waitForIdle()
        assertEquals("https://example.com", text)
    }

    @Test
    fun clearShowsOnlyWithTextAndEmptiesTheField() {
        show()
        compose.onNodeWithContentDescription("Clear link").assertDoesNotExist()
        text = "https://example.com"
        compose.onNodeWithContentDescription("Clear link").performClick()
        compose.waitForIdle()
        assertEquals("", text)
    }

    @Test
    fun pasteButtonCallsOnPaste() {
        show()
        compose.onNodeWithText("Paste").performClick()
        assertEquals(1, pastes)
    }

    @Test
    fun showsStatusLine() {
        show(initial = "https://example.com", status = "Preview fetched")
        compose.onNodeWithText("Preview fetched").assertIsDisplayed()
    }
}
