package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FilterLinksUseCase
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.link
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterLinksUseCaseTest {
    private val filter = FilterLinksUseCase()
    private val links = listOf(
        link(1, title = "Writing a memory allocator in C", category = dev, domain = "github.com"),
        link(2, title = "Speculative decoding", category = ai, domain = "huggingface.co", tags = listOf("llm")),
        link(3, title = "Unsorted thing", category = null, domain = "example.org"),
    )

    private fun ids(f: LinkFilter, q: String) = filter(links, f, q).map { it.id }

    @Test
    fun `all with empty query keeps everything`() = assertEquals(listOf(1L, 2L, 3L), ids(LinkFilter.All, "  "))

    @Test
    fun `category filter keeps only that category`() =
        assertEquals(listOf(2L), ids(LinkFilter.InCategory(ai.id), ""))

    @Test
    fun `query matches title domain category and tags case insensitively`() {
        assertEquals(listOf(1L), ids(LinkFilter.All, "MEMORY"))
        assertEquals(listOf(2L), ids(LinkFilter.All, "hugging"))
        assertEquals(listOf(1L), ids(LinkFilter.All, "dev"))
        assertEquals(listOf(2L), ids(LinkFilter.All, "llm"))
    }

    @Test
    fun `every word of the query must match`() {
        assertEquals(listOf(1L), ids(LinkFilter.All, "allocator github"))
        assertEquals(emptyList<Long>(), ids(LinkFilter.All, "allocator huggingface"))
    }

    @Test
    fun `query and category filter combine`() =
        assertEquals(emptyList<Long>(), ids(LinkFilter.InCategory(dev.id), "decoding"))

    @Test
    fun `Unsorted filters and searches links without a category`() {
        val sorted = TestData.link(1, title = "Kotlin", category = TestData.dev)
        val loose = TestData.link(2, title = "Recipe", category = null)
        val filter = FilterLinksUseCase()
        assertEquals(listOf(loose), filter(listOf(sorted, loose), LinkFilter.InCategory(Category.UNSORTED_ID), ""))
        assertEquals(listOf(loose), filter(listOf(sorted, loose), LinkFilter.All, "unsorted"))
    }
}
