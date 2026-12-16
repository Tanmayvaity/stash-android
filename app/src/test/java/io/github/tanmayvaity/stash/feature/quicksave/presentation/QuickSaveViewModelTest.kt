package io.github.tanmayvaity.stash.feature.quicksave.presentation

import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.usecase.DeleteLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.MoveLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.ParseLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PrepareLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SuggestTagsUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class QuickSaveViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule(StandardTestDispatcher())

    private val fetcher = mockk<LinkPreviewFetcher>()
    private val settings = FakeSettingsRepository()
    private val classifier = mockk<LinkClassifier>()
    private val repo = mockk<SaveRepository>(relaxUnitFun = true)
    private val saved = slot<NewLink>()
    private val links = mockk<LinkRepository>(relaxUnitFun = true)

    init {
        coEvery { repo.findByUrl(any()) } returns null
        coEvery { repo.save(capture(saved)) } returns 5
        coEvery { fetcher.fetch(any()) } returns LinkPreview("A practical guide to KV-cache quantization", null, null, 9)
        coEvery { classifier.classify(any(), any()) } returns CategorySuggestion(ai, MatchStrength.Strong, "why")
    }

    private val categories = FakeCategoryRepository()

    private fun viewModel(text: String?, subject: String? = null) = QuickSaveViewModel(
        sharedText = text,
        sharedSubject = subject,
        categoryRepository = categories,
        prepareLink = PrepareLinkUseCase(ParseLinkUseCase(), fetcher, classifier, SuggestTagsUseCase(), repo),
        saveLink = SaveLinkUseCase(repo),
        moveLink = MoveLinkUseCase(repo),
        getSaveOptions = GetSaveOptionsUseCase(settings),
        settingsRepository = settings,
        deleteLink = DeleteLinkUseCase(links),
        createCategory = CreateCategoryUseCase(categories),
    )

    @Test
    fun `saves the shared link into the suggested category`() = runTest {
        val vm = viewModel("Check this out https://blog.example.ai/kv-cache-quantization")
        assertEquals("Saving to Stash…", vm.uiState.value.heading)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Saved to Stash", state.heading)
        assertEquals(QuickSaveStage.Saved(ai, autoSorted = true, alreadySaved = false), state.stage)
        assertEquals("blog.example.ai", state.domain)
        assertEquals(ai.id, saved.captured.categoryId)
        assertTrue(saved.captured.autoSorted)
    }

    @Test
    fun `changing the category moves the saved link`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onToggleChange()
        assertTrue(vm.uiState.value.changing)

        vm.onCategoryPicked(dev.id)
        advanceUntilIdle()

        coVerify { repo.moveToCategory(5, dev.id) }
        assertEquals(QuickSaveStage.Saved(dev, autoSorted = false, alreadySaved = false), vm.uiState.value.stage)
        assertEquals(false, vm.uiState.value.changing)
    }

    @Test
    fun `already saved links are not saved twice`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(8, category = dev)
        val vm = viewModel("https://example.com/8")
        advanceUntilIdle()
        assertEquals("Already in Stash", vm.uiState.value.heading)
        coVerify(exactly = 0) { repo.save(any()) }
    }

    @Test
    fun `open stash hands the link over and takes back the quick save`() = runTest {
        val vm = viewModel("Check this out https://blog.example.ai/kv-cache-quantization")
        var opened: String? = "not called"
        vm.onOpenStash { opened = it } // before the save finishes: waits for it
        advanceUntilIdle()
        assertEquals("https://blog.example.ai/kv-cache-quantization", opened)
        coVerify(exactly = 1) { links.deleteLink(5) }
    }

    @Test
    fun `open stash keeps a link that was already saved`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(8, category = dev)
        val vm = viewModel("https://example.com/8")
        advanceUntilIdle()
        var opened: String? = null
        vm.onOpenStash { opened = it }
        advanceUntilIdle()
        assertEquals("https://example.com/8", opened)
        coVerify(exactly = 0) { links.deleteLink(any()) }
    }

    @Test
    fun `open stash without a link opens stash plainly`() = runTest {
        val vm = viewModel("hello there")
        var opened: String? = "not called"
        vm.onOpenStash { opened = it }
        advanceUntilIdle()
        assertEquals(null, opened)
    }

    @Test
    fun `shared text without a link`() = runTest {
        val vm = viewModel("hello there")
        advanceUntilIdle()
        assertEquals(QuickSaveStage.NoLink, vm.uiState.value.stage)
    }

    @Test
    fun `subject is the title when the page has no preview`() = runTest {
        coEvery { fetcher.fetch(any()) } returns null
        val vm = viewModel("https://example.com/p", subject = "Shared title")
        advanceUntilIdle()
        assertEquals("Shared title", vm.uiState.value.title)
    }

    @Test
    fun `ask before sorting opens the category picker`() = runTest {
        settings.setToggle(Toggle.AskBeforeSorting, true)
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.changing)
    }

    @Test
    fun `closing confirms the save with its category`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        assertEquals(null, vm.closingMessage()) // still saving
        advanceUntilIdle()
        assertEquals("Saved to Stash · ${ai.name}", vm.closingMessage())
    }

    @Test
    fun `a category made in the sheet gets the link`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onCreateCategory("Papers")
        advanceUntilIdle()
        val stage = vm.uiState.value.stage as QuickSaveStage.Saved
        assertEquals("Papers", stage.category?.name)
        assertTrue(vm.uiState.value.categories.any { it.name == "Papers" })
        assertEquals("Saved to Stash · Papers", vm.closingMessage())
    }

    @Test
    fun `closing confirms the category picked in the sheet`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onCategoryPicked(dev.id)
        advanceUntilIdle()
        assertEquals("Saved to Stash · ${dev.name}", vm.closingMessage())
    }

    @Test
    fun `closing confirms an unsorted save without a category`() = runTest {
        coEvery { classifier.classify(any(), any()) } returns null
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        assertEquals("Saved to Stash", vm.closingMessage())
    }

    @Test
    fun `closing says a link was already in stash`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(8, category = dev)
        val vm = viewModel("https://example.com/8")
        advanceUntilIdle()
        assertEquals("Already in Stash · ${dev.name}", vm.closingMessage())
    }

    @Test
    fun `closing confirms nothing without a link or after open stash`() = runTest {
        val noLink = viewModel("hello there")
        advanceUntilIdle()
        assertEquals(null, noLink.closingMessage())

        val handedOver = viewModel("https://blog.example.ai/x")
        handedOver.onOpenStash { }
        advanceUntilIdle()
        assertEquals(null, handedOver.closingMessage())
    }
}
