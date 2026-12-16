package io.github.tanmayvaity.stash.feature.settings.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.NavigationRow
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.links.presentation.component.SelectionBar
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Narrow screen with large text: labels must stay on one line instead of breaking mid-word. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w320dp-h640dp-xxhdpi")
class SmallScreenLayoutTest {
    @get:Rule val compose = createComposeRule()

    private fun narrow(content: @Composable () -> Unit) {
        compose.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 1.3f)) {
                StashTheme(darkTheme = false) { Box(Modifier.width(300.dp)) { content() } }
            }
        }
    }

    private fun SemanticsNodeInteraction.lineCount(): Int {
        val results = mutableListOf<TextLayoutResult>()
        fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        return results.first().lineCount
    }

    @Test
    fun themeButtonLabelsStayOnOneLine() {
        narrow {
            AppearancePicker(
                selected = ThemeMode.System,
                onSelect = {},
                colorStyle = ColorStyle.Stash,
                onColorStyle = {},
                shape = RoundedCornerShape(24.dp),
            )
        }
        listOf("System", "Light", "Dark").forEach { label ->
            assertEquals(label, 1, compose.onNodeWithText(label, useUnmergedTree = true).lineCount())
        }
    }

    @Test
    fun navigationRowTitleStaysOnOneLineWithALongValue() {
        narrow {
            NavigationRow(
                title = "Import links",
                value = "Sorting imported links · 12 of 80",
                onClick = {},
                shape = RoundedCornerShape(24.dp),
            )
        }
        assertEquals(1, compose.onNodeWithText("Import links", useUnmergedTree = true).lineCount())
        compose.onNodeWithText("Sorting imported links · 12 of 80", useUnmergedTree = true).assertExists()
    }

    @Test
    fun allThreeColourStylesShowOnASmallScreen() {
        var picked: ColorStyle? = null
        narrow {
            AppearancePicker(
                selected = ThemeMode.System,
                onSelect = {},
                colorStyle = ColorStyle.Stash,
                onColorStyle = { picked = it },
                shape = RoundedCornerShape(24.dp),
            )
        }
        listOf("Stash", "Wallpaper", "Gruvbox").forEach { compose.onNodeWithText(it, useUnmergedTree = true).assertExists() }
        compose.onNodeWithText("Gruvbox", useUnmergedTree = true).performClick()
        assertEquals(ColorStyle.Gruvbox, picked)
    }

    @Test
    fun selectionCountStaysOnOneLine() {
        narrow { SelectionBar(count = 12, allSelected = false, onClose = {}, onSelectAll = {}, onDelete = {}) }
        val count = runCatching { compose.onNodeWithText("12 selected", useUnmergedTree = true).fetchSemanticsNode() }
            .map { compose.onNodeWithText("12 selected", useUnmergedTree = true) }
            .getOrElse { compose.onNodeWithText("12", useUnmergedTree = true) }
        assertEquals(1, count.lineCount())
        assertEquals(1, compose.onNodeWithText("Select all", useUnmergedTree = true).lineCount())
    }
}
