package io.github.tanmayvaity.stash.feature.links.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareLinkSheetContent
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareTarget
import io.github.tanmayvaity.stash.testing.TestData.dev
import org.junit.Assert.assertEquals
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class LinksScreenTest {
    @get:Rule val compose = createComposeRule()

    private val item = LinkItemUi(
        id = 1,
        title = "Writing a memory allocator in C, step by step",
        url = "https://github.com/example/malloc",
        domain = "github.com",
        time = "2h ago",
        category = dev,
        autoSorted = true,
    )

    private val state = LinksUiState(
        chips = listOf(FilterChipUi(null, "All", true), FilterChipUi(dev.id, "Dev", false)),
        groups = listOf(LinkGroupUi(DateGroup.Today, listOf(item))),
        totalLinks = 1,
        categoryCount = 1,
        isLoading = false,
    )

    @Test
    fun rendersMockupSections() {
        compose.setContent { StashTheme(darkTheme = false) { LinksScreen(state, {}, {}, LinksActions()) } }

        compose.onNodeWithText("Your links").assertIsDisplayed()
        compose.onNodeWithText("1 link in 1 category, sorted for you").assertIsDisplayed()
        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithText(item.title).assertIsDisplayed()
        compose.onNodeWithText("github.com · 2h ago").assertIsDisplayed()
        compose.onNodeWithText("Save link").assertIsDisplayed()
        compose.onAllNodesWithContentDescription("Auto-sorted").fetchSemanticsNodes().size.let { assertEquals(1, it) }
    }

    @Test
    fun plainLayoutListsAddressesWithoutDateHeadings() {
        var opened: LinkItemUi? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(
                    state.copy(layout = LinkLayout.Plain),
                    {},
                    {},
                    LinksActions(onOpenLink = { opened = it }),
                )
            }
        }

        compose.onNodeWithText(item.url).assertIsDisplayed()
        compose.onAllNodesWithText("Today").fetchSemanticsNodes().let { assertEquals(0, it.size) }
        compose.onAllNodesWithText(item.title).fetchSemanticsNodes().let { assertEquals(0, it.size) }
        compose.onNodeWithText(item.url).performClick()
        assertEquals(item, opened)
    }

    @Test
    fun previewsLayoutShowsTheLetterWhenThereIsNoPicture() {
        var opened: LinkItemUi? = null
        var copied: LinkItemUi? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(
                    state.copy(layout = LinkLayout.Previews),
                    {},
                    {},
                    LinksActions(onOpenLink = { opened = it }, onCopyLink = { copied = it }),
                )
            }
        }

        compose.onNodeWithText("G").assertIsDisplayed()
        compose.onNodeWithText(item.title).assertIsDisplayed()
        compose.onNodeWithText("github.com · 2h ago").assertIsDisplayed()
        compose.onNodeWithContentDescription("Copy link").performClick()
        compose.onNodeWithText(item.title).performClick()
        assertEquals(item, copied)
        assertEquals(item, opened)
    }

    @Test
    fun layoutMenuOffersPreviews() {
        var chosen: LinkLayout? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(state, {}, {}, LinksActions(onLayoutChosen = { chosen = it }))
            }
        }
        compose.onNodeWithContentDescription("Link layout: Cards").performClick()
        compose.onNodeWithText("Previews").performClick()
        assertEquals(LinkLayout.Previews, chosen)
    }

    @Test
    fun forwardsActions() {
        var copied: LinkItemUi? = null
        var filter: Long? = -1
        var saved = false
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(
                    state = state,
                    onQueryChange = {},
                    onFilterSelected = { filter = it },
                    actions = LinksActions(onSaveLink = { saved = true }, onCopyLink = { copied = it }),
                )
            }
        }

        compose.onNodeWithContentDescription("Copy link").performClick()
        compose.onAllNodesWithText("Dev")[0].performClick() // chip comes before the tag
        compose.onNodeWithText("Save link").performClick()

        assertEquals(item, copied)
        assertEquals(dev.id, filter)
        assertEquals(true, saved)
    }

    @Test
    fun clearButtonShowsOnlyWhileSearching() {
        var query by mutableStateOf("")
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(state.copy(query = query), onQueryChange = { query = it }, onFilterSelected = {}, actions = LinksActions())
            }
        }
        compose.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        compose.onNodeWithContentDescription("Settings").assertDoesNotExist()
        query = "malloc"
        compose.onNodeWithContentDescription("Clear search").performClick()
        assertEquals("", query)
        compose.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }

    @Test
    fun showsEmptyStateWhenSearchFindsNothing() {
        compose.setContent {
            StashTheme(darkTheme = false) {
                LinksScreen(state.copy(groups = emptyList(), query = "zzz"), {}, {}, LinksActions())
            }
        }
        compose.onNodeWithText("Nothing matches that. Try another search or category.").assertIsDisplayed()
    }

    @Test
    fun shareSheetShowsTargetsAndReportsChoice() {
        var chosen: ShareTarget? = null
        compose.setContent {
            StashTheme(darkTheme = false) {
                ShareLinkSheetContent(item = item, onTarget = { chosen = it }, onCancel = {})
            }
        }
        compose.onNodeWithText("Share link").assertIsDisplayed()
        compose.onNodeWithText("https://github.com/example/malloc").assertIsDisplayed()
        compose.onNodeWithText("Messages").assertIsDisplayed()
        compose.onNodeWithText("More apps").assertIsDisplayed()
        compose.onNodeWithText("Copy as Markdown").performClick()
        assertEquals(ShareTarget.CopyMarkdown, chosen)
    }

    @Test
    fun unsortedChipSitsBesideAll() {
        val unsorted = Category.unsorted(pinned = true)
        val withUnsorted = state.copy(chips = state.chips + FilterChipUi(unsorted.id, unsorted.name, false, unsorted))
        compose.setContent { StashTheme(darkTheme = false) { LinksScreen(withUnsorted, {}, {}, LinksActions()) } }
        compose.onNodeWithText("All").assertIsDisplayed()
        compose.onNodeWithText("Unsorted").assertIsDisplayed()
    }
}
