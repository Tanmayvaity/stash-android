package io.github.tanmayvaity.stash.feature.save.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.ParseLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PrepareLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SuggestTagsUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.mockk.coVerify
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SaveViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule(StandardTestDispatcher())

    private val categories = FakeCategoryRepository()
    private val settings = FakeSettingsRepository()
    private val fetcher = mockk<LinkPreviewFetcher>()
    private val classifier = mockk<LinkClassifier>()
    private val repo = mockk<SaveRepository>()
    private val saved = slot<NewLink>()

    init {
        coEvery { repo.findByUrl(any()) } returns null
        coEvery { repo.save(capture(saved)) } returns 9
        coEvery { fetcher.fetch(any()) } returns LinkPreview("Build a KV store in Rust", "WAL", null, 12)
        coEvery { classifier.classify(any(), any()) } returns
            CategorySuggestion(dev, MatchStrength.Strong, "Matched from words like “Rust”.")
    }

    private fun viewModel(url: String? = null) = SaveViewModel(
        initialUrl = url,
        categoryRepository = categories,
        prepareLink = PrepareLinkUseCase(ParseLinkUseCase(), fetcher, classifier, SuggestTagsUseCase(), repo),
        saveLink = SaveLinkUseCase(repo),
        createCategory = CreateCategoryUseCase(categories),
        getSaveOptions = GetSaveOptionsUseCase(settings),
        observeCategories = ObserveCategoriesUseCase(categories, settings),
    )

    @Test
    fun `initial url is looked up and the suggestion preselected`() = runTest {
        val vm = viewModel("https://blog.example.dev/kv?utm_source=x")
        advanceUntilIdle()
        val state = vm.uiState.value

        assertEquals(LookupStatus.Ready, state.status)
        assertEquals("blog.example.dev", state.preview?.domain)
        assertEquals(12, state.preview?.readingMinutes)
        assertEquals(dev.id, state.selectedCategoryId)
        assertEquals("Save to Dev", state.saveLabel)
        assertEquals("Suggested · strong match", state.suggestion?.label)
        assertEquals(listOf("store", "rust"), state.tags)
        assertEquals(listOf(ai, Category.unsorted()), state.otherCategories)
    }

    @Test
    fun `typing is debounced and invalid input is flagged`() = runTest {
        val vm = viewModel()
        vm.onInputChange("not a")
        vm.onInputChange("not a link")
        assertEquals(LookupStatus.Loading, vm.uiState.value.status)
        advanceUntilIdle()
        assertEquals(LookupStatus.Invalid, vm.uiState.value.status)
        assertFalse(vm.uiState.value.canSave)
    }

    @Test
    fun `paste shows where the link came from`() = runTest {
        val vm = viewModel()
        vm.onPaste("https://a.dev/x")
        advanceUntilIdle()
        assertEquals("Pasted from clipboard · preview fetched", vm.uiState.value.statusText)
    }

    @Test
    fun `moving to another category saves it as not auto-sorted`() = runTest {
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        vm.onCategorySelected(ai.id)
        vm.onRemoveTag("rust")

        vm.effects.test {
            vm.onSave()
            advanceUntilIdle()
            assertEquals(SaveEffect.Saved("Saved to AI"), awaitItem())
        }
        assertEquals(ai.id, saved.captured.categoryId)
        assertFalse(saved.captured.autoSorted)
        assertFalse("rust" in saved.captured.tags)
        assertEquals("Build a KV store in Rust", saved.captured.title)
    }

    @Test
    fun `keeping the suggestion saves it as auto-sorted`() = runTest {
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        vm.onSave()
        advanceUntilIdle()
        assertTrue(saved.captured.autoSorted)
        assertEquals(dev.id, saved.captured.categoryId)
    }

    @Test
    fun `tapping the selected category leaves it unsorted`() = runTest {
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        vm.onCategorySelected(dev.id)
        assertNull(vm.uiState.value.selectedCategoryId)
        assertEquals("Save to Unsorted", vm.uiState.value.saveLabel)
    }

    @Test
    fun `picking the Unsorted chip saves the link with no category`() = runTest {
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        vm.onCategorySelected(Category.UNSORTED_ID)
        assertNull(vm.uiState.value.selectedCategoryId)
        vm.effects.test {
            vm.onSave()
            advanceUntilIdle()
            assertEquals(SaveEffect.Saved("Saved to Unsorted"), awaitItem())
        }
        assertNull(saved.captured.categoryId)
        assertFalse(saved.captured.autoSorted)
    }

    @Test
    fun `duplicates cannot be saved again`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(3, category = ai)
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        assertEquals("AI", vm.uiState.value.duplicateOf)
        assertEquals("Already saved in AI", vm.uiState.value.statusText)
        assertFalse(vm.uiState.value.canSave)
    }

    @Test
    fun `new category is created and selected`() = runTest {
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        vm.onCreateCategory("Recipes")
        advanceUntilIdle()
        assertEquals("Save to Recipes", vm.uiState.value.saveLabel)
    }

    @Test
    fun `settings turn off previews and sorting`() = runTest {
        settings.setToggle(Toggle.FetchPreviews, false)
        settings.setToggle(Toggle.AutoSort, false)
        val vm = viewModel("https://a.dev/x")
        advanceUntilIdle()
        assertNull(vm.uiState.value.suggestion)
        assertEquals("No preview for this page", vm.uiState.value.statusText)
        coVerify(exactly = 0) { fetcher.fetch(any()) }
    }
}
