package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.FileExamples
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class ExportFormatSheetTest {
    @get:Rule val compose = createComposeRule()

    private var picked: ExportFormat? = null

    private fun show(linkCount: Int = 12) {
        compose.setContent {
            StashTheme(darkTheme = false) {
                ExportFormatSheet(linkCount = linkCount, onPick = { picked = it }, onDismiss = {})
            }
        }
    }

    @Test
    fun startsOnJsonAndShowsTheLinkCount() {
        show()
        compose.onNodeWithText("12 links · saved to a file you choose").assertIsDisplayed()
        compose.onNodeWithText("Export as JSON").performClick()
        compose.waitForIdle()
        assertEquals(ExportFormat.Json, picked)
    }

    @Test
    fun exportsTheSelectedFormat() {
        show(linkCount = 1)
        compose.onNodeWithText("1 link · saved to a file you choose").assertIsDisplayed()
        compose.onNodeWithText("CSV", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Export as CSV").performClick()
        compose.waitForIdle()
        assertEquals(ExportFormat.Csv, picked)
    }

    @Test
    fun showsAnExampleOfTheSelectedFormat() {
        show()
        compose.onNodeWithText(FileExamples.of(ExportFormat.Json), useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Markdown", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(FileExamples.of(ExportFormat.Markdown), useUnmergedTree = true).assertExists()
    }
}
