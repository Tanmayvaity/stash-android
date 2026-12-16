package io.github.tanmayvaity.stash.feature.quicksave.presentation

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
        createCategory = CreateCategoryUseCase(categories),
    )

    /** Taps Save (or Done) and reports whether the sheet was asked to close. */
    private fun QuickSaveViewModel.confirm(): () -> Boolean {
        var closed = false
        onConfirm { closed = true }
        return { closed }
    }

    @Test
    fun `suggests a category but saves nothing until save is tapped`() = runTest {
        val vm = viewModel("Check this out https://blog.example.ai/kv-cache-quantization")
        assertEquals("Save to Stash", vm.uiState.value.heading)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Save to Stash", state.heading)
        assertEquals("Save", state.confirmLabel)
        assertEquals(QuickSaveStage.Ready(ai, autoSorted = true, alreadySaved = false), state.stage)
        assertEquals("blog.example.ai", state.domain)
        coVerify(exactly = 0) { repo.save(any()) }
        assertEquals(null, vm.closingMessage())
    }

    @Test
    fun `save stores the link in the suggested category and closes`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        val closed = vm.confirm()
        advanceUntilIdle()

        assertTrue(closed())
        assertEquals(ai.id, saved.captured.categoryId)
        assertTrue(saved.captured.autoSorted)
        assertEquals("Saved to Stash · ${ai.name}", vm.closingMessage())
    }

    @Test
    fun `save tapped while the page is still loading waits and then saves`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        val closed = vm.confirm()
        advanceUntilIdle()
        assertTrue(closed())
        coVerify(exactly = 1) { repo.save(any()) }
    }

    @Test
    fun `dismissing the sheet saves nothing and says nothing`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onCategoryPicked(dev.id)
        advanceUntilIdle()
        coVerify(exactly = 0) { repo.save(any()) }
        coVerify(exactly = 0) { repo.moveToCategory(any(), any()) }
        assertEquals(null, vm.closingMessage())
    }

    @Test
    fun `a picked category is used when saving`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onToggleChange()
        assertTrue(vm.uiState.value.changing)
        vm.onCategoryPicked(dev.id)
        assertEquals(QuickSaveStage.Ready(dev, autoSorted = false, alreadySaved = false), vm.uiState.value.stage)
        assertEquals(false, vm.uiState.value.changing)

        vm.confirm()
        advanceUntilIdle()
        assertEquals(dev.id, saved.captured.categoryId)
        assertEquals(false, saved.captured.autoSorted)
        assertEquals("Saved to Stash · ${dev.name}", vm.closingMessage())
    }

    @Test
    fun `already saved links are not saved twice`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(8, category = dev)
        val vm = viewModel("https://example.com/8")
        advanceUntilIdle()
        assertEquals("Already in Stash", vm.uiState.value.heading)
        assertEquals("Done", vm.uiState.value.confirmLabel)
        vm.confirm()
        advanceUntilIdle()
        coVerify(exactly = 0) { repo.save(any()) }
        coVerify(exactly = 0) { repo.moveToCategory(any(), any()) }
        assertEquals("Already in Stash · ${dev.name}", vm.closingMessage())
    }

    @Test
    fun `an already saved link moves only when done is tapped`() = runTest {
        coEvery { repo.findByUrl(any()) } returns TestData.link(8, category = dev)
        val vm = viewModel("https://example.com/8")
        advanceUntilIdle()
        vm.onCategoryPicked(ai.id)
        advanceUntilIdle()
        coVerify(exactly = 0) { repo.moveToCategory(any(), any()) }
        vm.confirm()
        advanceUntilIdle()
        coVerify(exactly = 1) { repo.moveToCategory(8, ai.id) }
        assertEquals("Moved in Stash · ${ai.name}", vm.closingMessage())
    }

    @Test
    fun `open stash hands the link over without saving or deleting`() = runTest {
        val vm = viewModel("Check this out https://blog.example.ai/kv-cache-quantization")
        var opened: String? = "not called"
        vm.onOpenStash { opened = it } // before the page has loaded: waits for it
        advanceUntilIdle()
        assertEquals("https://blog.example.ai/kv-cache-quantization", opened)
        coVerify(exactly = 0) { repo.save(any()) }
        assertEquals(null, vm.closingMessage())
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
        assertEquals("Done", vm.uiState.value.confirmLabel)
        val closed = vm.confirm()
        advanceUntilIdle()
        assertTrue(closed())
        assertEquals(null, vm.closingMessage())
    }

    @Test
    fun `subject is the title when the page has no preview`() = runTest {
        coEvery { fetcher.fetch(any()) } returns null
        val vm = viewModel("https://example.com/p", subject = "Shared title")
        advanceUntilIdle()
        assertEquals("Shared title", vm.uiState.value.title)
    }

    @Test
    fun `with suggestions off no category is picked and the picker opens`() = runTest {
        settings.setToggle(Toggle.SuggestCategory, false)
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.changing)
        assertEquals(QuickSaveStage.Ready(null, autoSorted = false, alreadySaved = false), vm.uiState.value.stage)
    }

    @Test
    fun `a category made in the sheet is used when saving`() = runTest {
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.onCreateCategory("Papers")
        advanceUntilIdle()
        val stage = vm.uiState.value.stage as QuickSaveStage.Ready
        assertEquals("Papers", stage.category?.name)
        assertTrue(vm.uiState.value.categories.any { it.name == "Papers" })
        vm.confirm()
        advanceUntilIdle()
        assertEquals("Saved to Stash · Papers", vm.closingMessage())
    }

    @Test
    fun `an unsorted save says so without a category`() = runTest {
        coEvery { classifier.classify(any(), any()) } returns null
        val vm = viewModel("https://blog.example.ai/x")
        advanceUntilIdle()
        vm.confirm()
        advanceUntilIdle()
        assertEquals(null, saved.captured.categoryId)
        assertEquals("Saved to Stash", vm.closingMessage())
    }
}
