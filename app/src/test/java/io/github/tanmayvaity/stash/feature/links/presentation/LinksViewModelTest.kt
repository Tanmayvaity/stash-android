package io.github.tanmayvaity.stash.feature.links.presentation

import org.junit.Assert.assertFalse
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.UndoMoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.MoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.move.LinkMoving
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.flow.first
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.testing.FakeInAppBrowserSupport
import io.github.tanmayvaity.stash.feature.browser.domain.usecase.DecideLinkOpeningUseCase
import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.links.data.InMemoryLinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FilterLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.RestoreLinksUseCase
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
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.SetLinkLayoutUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetPinnedCategoriesUseCase
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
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
            link(1, title = "Allocator", category = dev, savedAt = now.minusHours(2).toInstant(), imageUrl = "https://example.com/cover.png"),
            link(2, title = "Attention", category = ai, savedAt = now.minusDays(1).toInstant()),
        ),
    )
    private val categories = FakeCategoryRepository()
    private val settings = FakeSettingsRepository()
    private val saveRepo = mockk<SaveRepository> { coEvery { findByUrl(any()) } returns null }

    private fun viewModel() = LinksViewModel(
        observeLinkGroups = ObserveLinkGroupsUseCase(links, FilterLinksUseCase(), GroupLinksByDateUseCase(TestData.clock)),
        linkRepository = links,
        observeCategories = ObserveCategoriesUseCase(categories, settings),
        filterSelection = InMemoryLinkFilterSelection(),
        settingsRepository = settings,
        findNewClipboardLink = FindNewClipboardLinkUseCase(ParseLinkUseCase(), saveRepo),
        formatLinkText = FormatLinkTextUseCase(),
        deleteLinks = DeleteLinksUseCase(links),
        restoreLinks = RestoreLinksUseCase(links),
        setLinkLayout = SetLinkLayoutUseCase(settings),
        setPinnedCategories = SetPinnedCategoriesUseCase(categories, settings),
        decideLinkOpening = DecideLinkOpeningUseCase(browserSupport),
        moving = LinkMoving(MoveLinksUseCase(links), UndoMoveLinksUseCase(links), CreateCategoryUseCase(categories), ObserveCategoriesUseCase(categories, settings)),
        clock = TestData.clock,
    )

    private val browserSupport = FakeInAppBrowserSupport()

    @Test
    fun `tapping a link follows the open links in setting`() = runTest {
        val vm = viewModel()
        val item = vm.uiState.first { !it.isLoading }.groups.first().links.first()
        vm.effects.test {
            vm.onOpen(item)
            assertEquals(LinksEffect.OpenUrl(item.url), awaitItem())

            settings.setOpenLinksIn(OpenLinksIn.InAppBrowser)
            runCurrent()
            vm.onOpen(item)
            assertEquals(LinksEffect.OpenInApp(item.url), awaitItem())

            browserSupport.isSupported = false
            vm.onOpen(item)
            assertEquals(LinksEffect.OpenUrl(item.url), awaitItem())
        }
    }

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
    fun `page pictures show only while previews are fetched`() = runTest {
        viewModel().uiState.test {
            assertEquals("https://example.com/cover.png", expectMostRecentItem().groups[0].links[0].imageUrl)
            settings.setToggle(Toggle.FetchPreviews, false)
            assertEquals(null, expectMostRecentItem().groups[0].links[0].imageUrl)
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

    private fun LinksUiState.item(id: Long) = groups.flatMap { it.links }.first { it.id == id }

    @Test
    fun `long press starts selecting and taps toggle links`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            val start = expectMostRecentItem()
            assertEquals(false, start.selecting)
            vm.onLongPress(start.item(1))
            assertEquals(setOf(1L), expectMostRecentItem().selectedIds)
            vm.onToggleSelected(start.item(2))
            assertEquals(setOf(1L, 2L), expectMostRecentItem().selectedIds)
            vm.onToggleSelected(start.item(1))
            assertEquals(setOf(2L), expectMostRecentItem().selectedIds)
            vm.onClearSelection()
            assertEquals(false, expectMostRecentItem().selecting)
        }
    }

    @Test
    fun `select all ticks every visible link, then clears`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            vm.onLongPress(expectMostRecentItem().item(1))
            vm.onSelectAll()
            val all = expectMostRecentItem()
            assertEquals(setOf(1L, 2L), all.selectedIds)
            assertTrue(all.allSelected)
            vm.onSelectAll()
            assertEquals(emptySet<Long>(), expectMostRecentItem().selectedIds)
        }
    }

    @Test
    fun `deleting selected links offers undo, which puts them back`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            val start = expectMostRecentItem()
            vm.onLongPress(start.item(1))
            vm.onToggleSelected(start.item(2))
            cancelAndIgnoreRemainingEvents()
        }
        vm.effects.test {
            vm.onDeleteSelected()
            assertEquals(LinksEffect.Deleted("Deleted 2 links"), awaitItem())
        }
        assertEquals(emptyList<Long>(), links.links.value.map { it.id })
        assertEquals(false, vm.uiState.value.selecting)

        vm.onUndoDelete()
        assertEquals(setOf(1L, 2L), links.links.value.map { it.id }.toSet())
    }

    @Test
    fun `deleting one link says so`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            vm.onLongPress(expectMostRecentItem().item(2))
            cancelAndIgnoreRemainingEvents()
        }
        vm.effects.test {
            vm.onDeleteSelected()
            assertEquals(LinksEffect.Deleted("Deleted 1 link"), awaitItem())
        }
        assertEquals(listOf(1L), links.links.value.map { it.id })
    }

    @Test
    fun `chosen layout is shown and remembered`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(LinkLayout.Cards, expectMostRecentItem().layout)
            vm.onLayoutChosen(LinkLayout.Compact)
            assertEquals(LinkLayout.Compact, expectMostRecentItem().layout)
            vm.onLayoutChosen(LinkLayout.Plain)
            assertEquals(LinkLayout.Plain, expectMostRecentItem().layout)
            assertEquals(LinkLayout.Plain, settings.state.value.linkLayout)
        }
    }

    @Test
    fun `home chips show only pinned categories, plus the one being filtered by`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(listOf("All", "Dev", "AI"), expectMostRecentItem().chips.map { it.label })
            vm.onPinnedChosen(setOf(dev.id))
            assertEquals(listOf("All", "Dev"), expectMostRecentItem().chips.map { it.label })
            // Filtering by AI from the Categories tab keeps its chip visible though it isn't pinned.
            vm.onFilterSelected(ai.id)
            val state = expectMostRecentItem()
            assertEquals(listOf("All", "Dev", "AI"), state.chips.map { it.label })
            assertEquals(listOf(false, false, true), state.chips.map { it.selected })
            assertEquals(listOf(true, false, false), state.categories.map { it.pinned })
            // Unsorted is pinned like any other category.
            vm.onPinnedChosen(setOf(dev.id, Category.UNSORTED_ID))
            assertEquals(listOf("All", "Dev", "AI", "Unsorted"), expectMostRecentItem().chips.map { it.label })
            assertEquals(true, settings.state.value.pinUnsorted)
        }
    }

    @Test
    fun `moving selected links clears auto-sort and can be undone`() = runTest {
        links.links.value = links.links.value.map { it.copy(autoSorted = true) }
        val vm = viewModel()
        vm.uiState.test {
            val start = expectMostRecentItem()
            vm.onLongPress(start.item(1))
            vm.onToggleSelected(start.item(2))
            expectMostRecentItem()
            vm.onMoveSelected()
            // Dev and AI: no shared category, so nothing is picked and Move waits for a pick.
            val sheet = vm.moveSheet.value!!
            assertEquals("Move 2 links to…", sheet.title)
            assertNull(sheet.currentId)
            assertFalse(sheet.canMove)

            vm.effects.test {
                vm.onMovePick(ai.id)
                vm.onMoveConfirm()
                assertEquals(LinksEffect.Moved("Moved 2 links to AI"), awaitItem())
            }
            assertNull(vm.moveSheet.value)
            assertEquals(emptySet<Long>(), expectMostRecentItem().selectedIds)
            assertEquals(listOf(ai, ai), links.links.value.map { it.category })
            assertEquals(listOf(false, false), links.links.value.map { it.autoSorted })

            vm.onUndoMove()
            runCurrent()
            assertEquals(listOf(dev, ai), links.links.value.map { it.category })
            assertEquals(listOf(true, true), links.links.value.map { it.autoSorted })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `one link starts on its category and can go to Unsorted`() = runTest {
        val vm = viewModel()
        val item = vm.uiState.first { !it.isLoading }.item(1)
        vm.onLongPress(item)
        vm.onMoveSelected()
        assertEquals(dev.id, vm.moveSheet.value!!.pickedId)
        assertFalse(vm.moveSheet.value!!.canMove) // already in Dev
        vm.effects.test {
            vm.onMovePick(Category.UNSORTED_ID)
            vm.onMoveConfirm()
            assertEquals(LinksEffect.Moved("Moved to Unsorted"), awaitItem())
        }
        assertNull(links.links.value.first { it.id == 1L }.category)
    }

    @Test
    fun `a new category made in the move sheet is picked`() = runTest {
        val vm = viewModel()
        vm.onLongPress(vm.uiState.first { !it.isLoading }.item(1))
        vm.onMoveSelected()
        vm.onMoveCreateCategory("Rust", 2, null)
        runCurrent()
        val created = categories.categories.value.first { it.name == "Rust" }
        assertEquals(created.id, vm.moveSheet.value!!.pickedId)
        vm.effects.test {
            vm.onMoveCreateCategory(" ", 2, null)
            assertEquals(LinksEffect.Message("Give the category a name"), awaitItem())
        }
        vm.onMoveDismiss()
        assertNull(vm.moveSheet.value)
    }
}
