package io.github.tanmayvaity.stash.feature.categories.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.DeleteCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.DeleteSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetCategoryPinnedUseCase
import io.github.tanmayvaity.stash.feature.links.data.InMemoryLinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.FakeSiteRuleRepository
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.link
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CategoriesViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val categories = FakeCategoryRepository().apply { counts.value = mapOf(dev.id to 2, ai.id to 1) }
    private val rules = FakeSiteRuleRepository()
    private val filter = InMemoryLinkFilterSelection()
    private val settings = FakeSettingsRepository()

    private fun viewModel() = CategoriesViewModel(
        observeCategories = ObserveCategoriesUseCase(categories, settings),
        siteRuleRepository = rules,
        linkRepository = FakeLinkRepository(listOf(link(1), link(2), link(3, category = ai))),
        createCategory = CreateCategoryUseCase(categories),
        renameCategory = RenameCategoryUseCase(categories),
        deleteCategory = DeleteCategoryUseCase(categories),
        addSiteRule = AddSiteRuleUseCase(rules),
        deleteSiteRule = DeleteSiteRuleUseCase(rules),
        filterSelection = filter,
        settingsRepository = settings,
        setCategoryPinned = SetCategoryPinnedUseCase(categories, settings),
    )

    @Test
    fun `summarises categories and links`() = runTest {
        viewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals("2 categories · 3 links", state.summary)
            assertEquals("2 links", state.categories[0].countLabel())
        }
    }

    @Test
    fun `tapping a category opens its own screen and leaves the home filter alone`() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onShowLinks(ai.id)
            assertEquals(CategoriesEffect.OpenCategory(ai.id), awaitItem())
        }
        assertEquals(LinkFilter.All, filter.filter.value)
    }

    @Test
    fun `deleting the filtered category resets the filter`() = runTest {
        val vm = viewModel()
        filter.select(LinkFilter.InCategory(ai.id))
        vm.uiState.test {
            skipItems(1)
            vm.effects.test {
                vm.onDelete(ai.id)
                assertEquals(CategoriesEffect.Message("Deleted AI"), awaitItem())
            }
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals(LinkFilter.All, filter.filter.value)
    }

    @Test
    fun `invalid site rule explains the problem`() = runTest {
        val vm = viewModel()
        vm.effects.test {
            vm.onAddRule("nope", dev.id)
            assertEquals(CategoriesEffect.Message("Enter a site like youtube.com"), awaitItem())
        }
    }

    @Test
    fun `auto-sort switch updates settings`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(true, expectMostRecentItem().autoSort)
            vm.onAutoSortChange(false)
            assertEquals(false, expectMostRecentItem().autoSort)
        }
        assertEquals(false, settings.state.value.autoSort)
    }

    @Test
    fun `toggling pinned takes a category off home and puts it back`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            skipItems(1)
            vm.onTogglePinned(dev.id)
            assertEquals(false, expectMostRecentItem().categories.first { it.category.id == dev.id }.category.pinned)
            vm.onTogglePinned(dev.id)
            assertEquals(true, expectMostRecentItem().categories.first { it.category.id == dev.id }.category.pinned)
        }
    }

    @Test
    fun `Unsorted is listed last and can't be deleted`() = runTest {
        val vm = viewModel()
        vm.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(Category.unsorted(), state.categories.last().category)
            assertEquals("2 categories · 3 links", state.summary)
            assertEquals(listOf(dev, ai), state.ruleCategories)
        }
        vm.effects.test {
            vm.onDelete(Category.UNSORTED_ID)
            assertEquals(CategoriesEffect.Message("Unsorted can't be edited or deleted"), awaitItem())
        }
    }
}
