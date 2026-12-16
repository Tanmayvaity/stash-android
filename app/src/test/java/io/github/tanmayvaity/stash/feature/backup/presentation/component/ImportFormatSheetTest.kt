package io.github.tanmayvaity.stash.feature.backup.presentation.component

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.FileExamples
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class ImportFormatSheetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun eachFormatShowsItsExampleAndChooseFileOpensThePicker() {
        var chose = false
        compose.setContent {
            StashTheme(darkTheme = false) { ImportFormatSheet(onChooseFile = { chose = true }, onDismiss = {}) }
        }
        ImportFormat.entries.forEach { format ->
            compose.onNodeWithText(format.label, useUnmergedTree = true).performClick()
            compose.waitForIdle()
            compose.onNodeWithContentDescription("Example .${format.extension} file").assertExists()
            compose.onNodeWithText(FileExamples.of(format), useUnmergedTree = true).assertExists()
            compose.onNodeWithText(format.whatIsRead).assertExists()
        }
        compose.onNodeWithText("Files up to 10 MB. Links you already have are skipped.").assertExists()
        compose.onNodeWithText("Choose file").performClick()
        compose.waitForIdle()
        assertTrue(chose)
    }
}
