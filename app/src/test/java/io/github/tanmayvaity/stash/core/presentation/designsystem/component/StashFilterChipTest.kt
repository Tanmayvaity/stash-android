package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class StashFilterChipTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun exposesToggleStateAndForwardsClicks() {
        var clicks = 0
        compose.setContent {
            StashTheme(darkTheme = false) {
                androidx.compose.foundation.layout.Row {
                    StashFilterChip(label = "All", selected = true, onClick = {})
                    StashFilterChip(label = "Dev", selected = false, onClick = { clicks++ }, dot = Color.Blue)
                }
            }
        }
        compose.onNodeWithText("All", useUnmergedTree = false).assertIsOn()
        compose.onNodeWithText("Dev").assertIsOff().performClick()
        assertEquals(1, clicks)
    }
}
