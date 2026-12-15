package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.save.domain.usecase.ParseLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.PrepareLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveOptions
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SuggestTagsUseCase
import io.github.tanmayvaity.stash.testing.TestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrepareLinkUseCaseTest {
    private val fetcher = mockk<LinkPreviewFetcher>()
    private val classifier = mockk<LinkClassifier>()
    private val repo = mockk<SaveRepository>()
    private val prepare = PrepareLinkUseCase(ParseLinkUseCase(), fetcher, classifier, SuggestTagsUseCase(), repo)
    private val categories = listOf(TestData.dev)

    @Test
    fun `fetches preview, suggests a category and tags`() = runTest {
        val suggestion = CategorySuggestion(TestData.dev, MatchStrength.Strong, "why")
        coEvery { repo.findByUrl(any()) } returns null
        coEvery { fetcher.fetch("https://a.dev/rust") } returns LinkPreview("Rust allocators", null, null, 4)
        coEvery { classifier.classify(any(), categories) } returns suggestion

        val result = prepare("a.dev/rust?utm_source=x", categories, SaveOptions())!!

        assertEquals("https://a.dev/rust", result.link.url)
        assertEquals(suggestion, result.suggestion)
        assertEquals(listOf("rust", "allocators"), result.tags)
        assertNull(result.existing)
    }

    @Test
    fun `respects settings that turn steps off`() = runTest {
        val existing = TestData.link(3)
        coEvery { repo.findByUrl(any()) } returns existing

        val result = prepare(
            "https://a.dev/x",
            categories,
            SaveOptions(autoSort = false, fetchPreviews = false, warnDuplicates = true),
        )!!

        assertNull(result.preview)
        assertNull(result.suggestion)
        assertEquals(existing, result.existing)
        coVerify(exactly = 0) { fetcher.fetch(any()) }
        coVerify(exactly = 0) { classifier.classify(any(), any()) }
    }

    @Test
    fun `invalid input gives null`() = runTest {
        assertNull(prepare("not a link", categories, SaveOptions()))
    }
}
