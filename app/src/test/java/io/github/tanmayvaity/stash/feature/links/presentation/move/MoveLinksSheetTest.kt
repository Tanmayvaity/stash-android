package io.github.tanmayvaity.stash.feature.links.presentation.move

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.domain.model.Category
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
class MoveLinksSheetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun movesOnlyOnceAnotherCategoryIsPicked() {
        var sheet by mutableStateOf(MoveSheetUi(setOf(1L), currentId = dev.id, pickedId = dev.id))
        var moved = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                MoveLinksSheet(
                    sheet = sheet,
                    categories = listOf(dev, ai, Category.unsorted()),
                    onPick = { sheet = sheet.copy(pickedId = it) },
                    onCreateCategory = { _, _, _ -> },
                    onMove = { moved = true },
                    onDismiss = {},
                )
            }
        }
        compose.onNodeWithText("Move to…").assertExists()
        compose.onNode(hasText("Move") and hasClickAction()).assertIsNotEnabled()
        compose.onNodeWithText("Unsorted").performClick()
        assertEquals(Category.UNSORTED_ID, sheet.pickedId)
        compose.onNode(hasText("Move") and hasClickAction()).assertIsEnabled().performClick()
        compose.waitForIdle()
        assertEquals(true, moved)
    }
}
