package io.github.tanmayvaity.stash.feature.links.presentation

import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.links.data.InMemoryLinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FilterLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FormatLinkTextUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.component.ShareTarget
import org.junit.Assert.assertNull
import io.github.tanmayvaity.stash.feature.links.domain.usecase.GroupLinksByDateUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.usecase.FindNewClipboardLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.ParseLinkUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.core.model.CopyFormat
import io.mockk.coEvery
import io.mockk.mockk
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.link
import io.github.tanmayvaity.stash.testing.TestData.now
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LinksViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val links = FakeLinkRepository(
        listOf(
            link(1, title = "Allocator", category = dev, savedAt = now.minusHours(2).toInstant()),
            link(2, title = "Attention", category = ai, savedAt = now.minusDays(1).toInstant()),
        ),
    )
    private val categories = FakeCategoryRepository()
    private val settings = FakeSettingsRepository()
    private val saveRepo = mockk<SaveRepository> { coEvery { findByUrl(any()) } returns null }

    private fun viewModel() = LinksViewModel(
        observeLinkGroups = ObserveLinkGroupsUseCase(links, FilterLinksUseCase(), GroupLinksByDateUseCase(TestData.clock)),
        linkRepository = links,
        categoryRepository = categories,
        filterSelection = InMemoryLinkFilterSelection(),
        settingsRepository = settings,
        findNewClipboardLink = FindNewClipboardLinkUseCase(ParseLinkUseCase(), saveRepo),
        formatLinkText = FormatLinkTextUseCase(),
        clock = TestData.clock,
    )

    @Test
    fun `shows grouped links, chips and summary`() = runTest {
        viewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals(listOf(DateGroup.Today, DateGroup.Yesterday), state.groups.map { it.group })
            assertEquals("2h ago", state.groups[0].links[0].time)
            assertEquals(listOf("All", "Dev", "AI"), state.chips.map { it.label })
            assertTrue(state.chips[0].selected)
            assertEquals("2 links in 2 categories, sorted for you", state.summary)
        }
    }

    @Test
    fun `selecting a chip filters links`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            skipItems(1)
            vm.onFilterSelected(ai.id)
            val state = expectMostRecentItem()
            assertEquals(listOf(2L), state.groups.flatMap { g -> g.links.map { it.id } })
            assertEquals(listOf(false, false, true), state.chips.map { it.selected })
        }
    }

    @Test
    fun `search with no matches is empty`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            skipItems(1)
            vm.onQueryChange("nothing like this")
            val state = expectMostRecentItem()
            assertTrue(state.isEmpty)
            assertEquals("nothing like this", state.query)
        }
    }

    @Test
    fun `deleted category falls back to All`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            skipItems(1)
            vm.onFilterSelected(ai.id)
            categories.categories.value = listOf(dev)
            val state = expectMostRecentItem()
            assertTrue(state.chips.first().selected)
        }
    }

    @Test
    fun `copy emits the url with a confirmation`() = runTest {
        val vm = viewModel()
        lateinit var item: LinkItemUi
        vm.uiState.test {
            item = expectMostRecentItem().groups[0].links[0]
            cancelAndIgnoreRemainingEvents()
        }
        vm.effects.test {
            vm.onCopy(item)
            assertEquals(LinksEffect.CopyToClipboard("https://example.com/1", "Link copied"), awaitItem())
        }
    }

    @Test
    fun `share sheet opens, routes targets and closes`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            val item = expectMostRecentItem().groups[0].links[0]
            vm.onShare(item)
            assertEquals(item, expectMostRecentItem().sharing)

            vm.effects.test {
                vm.onShareTarget(item, ShareTarget.CopyMarkdown)
                assertEquals(
                    LinksEffect.CopyToClipboard("[Allocator](https://example.com/1)", "Copied as Markdown"),
                    awaitItem(),
                )
                vm.onShareTarget(item, ShareTarget.MoreApps)
                assertEquals(LinksEffect.ShareText("Allocator — https://example.com/1", "Allocator"), awaitItem())
            }
            assertNull(expectMostRecentItem().sharing)
        }
    }

    @Test
    fun `copy follows the copy format and category settings`() = runTest {
        settings.setCopyFormat(CopyFormat.TitleAndUrl)
        settings.setToggle(Toggle.IncludeCategory, true)
        val vm = viewModel()
        lateinit var item: LinkItemUi
        vm.uiState.test {
            item = expectMostRecentItem().groups[0].links[0]
            cancelAndIgnoreRemainingEvents()
        }
        vm.effects.test {
            vm.onCopy(item)
            assertEquals(
                LinksEffect.CopyToClipboard("Allocator — https://example.com/1\nSaved in Dev", "Link copied"),
                awaitItem(),
            )
        }
    }

    @Test
    fun `auto-sort off hides the banner text from the summary`() = runTest {
        settings.setToggle(Toggle.AutoSort, false)
        viewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals(false, state.autoSortEnabled)
            assertEquals("2 links in 2 categories", state.summary)
        }
    }

    @Test
    fun `offers a copied link once, and only when enabled`() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onClipboardText("see https://new.dev/a")
            assertEquals(LinksEffect.OfferClipboardLink("https://new.dev/a"), awaitItem())
            vm.onClipboardText("see https://new.dev/a")
            vm.onClipboardText("no link here")
            expectNoEvents()
        }
        settings.setToggle(Toggle.OfferClipboardLinks, false)
        vm.effects.test {
            vm.onClipboardText("https://other.dev/b")
            expectNoEvents()
        }
    }
}
