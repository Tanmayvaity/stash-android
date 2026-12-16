package io.github.tanmayvaity.stash.feature.categories.presentation.detail

import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.UndoMoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.MoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.move.LinkMoving
import io.github.tanmayvaity.stash.core.domain.model.Category
import kotlinx.coroutines.flow.first
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.testing.FakeInAppBrowserSupport
import io.github.tanmayvaity.stash.feature.browser.domain.usecase.DecideLinkOpeningUseCase
import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FilterLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FormatLinkTextUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.GroupLinksByDateUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.RestoreLinksUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.LinksEffect
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.link
import io.github.tanmayvaity.stash.testing.TestData.now
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.SetLinkLayoutUseCase

class CategoryLinksViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val links = FakeLinkRepository(
        listOf(
            link(1, title = "Allocator", category = dev, savedAt = now.minusHours(2).toInstant()),
            link(2, title = "Attention", category = ai, savedAt = now.minusDays(1).toInstant()),
            link(3, title = "Borrow checker", category = dev, savedAt = now.minusDays(1).toInstant()),
        ),
    )

    private val settings = FakeSettingsRepository()

    private fun viewModel(categoryId: Long = dev.id) = CategoryLinksViewModel(
        categoryId = categoryId,
        observeLinkGroups = ObserveLinkGroupsUseCase(links, FilterLinksUseCase(), GroupLinksByDateUseCase(TestData.clock)),
        settingsRepository = settings,
        formatLinkText = FormatLinkTextUseCase(),
        deleteLinks = DeleteLinksUseCase(links),
        restoreLinks = RestoreLinksUseCase(links),
        clock = TestData.clock,
        setLinkLayout = SetLinkLayoutUseCase(settings),
        decideLinkOpening = DecideLinkOpeningUseCase(FakeInAppBrowserSupport()),
        moving = LinkMoving(MoveLinksUseCase(links), UndoMoveLinksUseCase(links), CreateCategoryUseCase(categories), ObserveCategoriesUseCase(categories, settings)),
    )

    private val categories = FakeCategoryRepository()

    @Test
    fun `tapping a link opens it in-app when chosen`() = runTest {
        settings.setOpenLinksIn(OpenLinksIn.InAppBrowser)
        val vm = viewModel()
        val item = vm.uiState.first { !it.isLoading }.groups.first().links.first()
        vm.effects.test {
            vm.onOpen(item)
            assertEquals(LinksEffect.OpenInApp(item.url), awaitItem())
        }
    }

    @Test
    fun `chosen layout is shown and shared with home`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(LinkLayout.Cards, expectMostRecentItem().layout)
            vm.onLayoutChosen(LinkLayout.Plain)
            assertEquals(LinkLayout.Plain, expectMostRecentItem().layout)
        }
        assertEquals(LinkLayout.Plain, settings.state.value.linkLayout)
    }

    @Test
    fun `shows only the category's links`() = runTest {
        viewModel().uiState.test {
            val ids = expectMostRecentItem().groups.flatMap { g -> g.links.map { it.id } }
            assertEquals(listOf(1L, 3L), ids)
        }
    }

    @Test
    fun `selected links are deleted with undo`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            val state = expectMostRecentItem()
            vm.onToggleSelected(state.groups[0].links[0])
            vm.onSelectAll()
            assertEquals(setOf(1L, 3L), expectMostRecentItem().selectedIds)
            cancelAndIgnoreRemainingEvents()
        }
        vm.effects.test {
            vm.onDeleteSelected()
            assertEquals(LinksEffect.Deleted("Deleted 2 links"), awaitItem())
        }
        assertEquals(listOf(2L), links.links.value.map { it.id })
        vm.onUndoDelete()
        assertEquals(setOf(1L, 2L, 3L), links.links.value.map { it.id }.toSet())
    }

    @Test
    fun `Unsorted's screen shows the links without a category`() = runTest {
        links.links.value = links.links.value + link(4, title = "Recipe", category = null)
        viewModel(Category.UNSORTED_ID).uiState.test {
            assertEquals(listOf(4L), expectMostRecentItem().groups.flatMap { g -> g.links.map { it.id } })
        }
    }

    @Test
    fun `selected links move out of the category`() = runTest {
        val vm = viewModel()
        val state = vm.uiState.first { !it.isLoading }
        vm.onToggleSelected(state.groups.flatMap { it.links }.first { it.id == 3L })
        vm.onMoveSelected()
        vm.effects.test {
            vm.onMovePick(ai.id)
            vm.onMoveConfirm()
            assertEquals(LinksEffect.Moved("Moved to AI"), awaitItem())
        }
        vm.uiState.test { assertEquals(listOf(1L), expectMostRecentItem().groups.flatMap { g -> g.links.map { it.id } }) }
    }
}
