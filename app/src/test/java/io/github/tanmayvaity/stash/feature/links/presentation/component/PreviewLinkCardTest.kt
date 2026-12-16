package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi
import io.github.tanmayvaity.stash.testing.TestData.dev
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import androidx.compose.foundation.shape.RoundedCornerShape

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class PreviewLinkCardTest {
    @get:Rule val compose = createComposeRule()

    private val item = LinkItemUi(1, "A memory allocator", "https://github.com/a", "github.com", "2h ago", dev, false)

    private fun show(width: Dp, fontScale: Float) = compose.setContent {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            StashTheme(darkTheme = false) {
                PreviewLinkCard(item, RoundedCornerShape(24.dp), {}, {}, {}, Modifier.width(width))
            }
        }
    }

    @Test
    fun pictureSitsAboveTheTitleOnAWideCard() {
        show(380.dp, 1f)
        val letter = compose.onNodeWithText("G", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val title = compose.onNodeWithText(item.title, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("$letter / $title", letter.bottom <= title.top)
    }

    @Test
    fun pictureSitsBesideTheTitleWithLargeText() {
        show(300.dp, 2f)
        val letter = compose.onNodeWithText("G", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val title = compose.onNodeWithText(item.title, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("$letter / $title", letter.right <= title.left)
    }
}
