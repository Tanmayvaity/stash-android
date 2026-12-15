package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.feature.save.domain.usecase.SuggestTagsUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class SuggestTagsUseCaseTest {
    private val suggest = SuggestTagsUseCase()

    @Test
    fun `keywords come first then useful title words`() {
        assertEquals(
            listOf("databases", "rust", "key-value"),
            suggest("Build a key-value store in Rust, part 1", keywords = listOf("Databases", "Rust")),
        )
    }

    @Test
    fun `skips stop words numbers and short words`() {
        assertEquals(listOf("attention"), suggest("Attention Is All You Need 2017"))
    }

    @Test
    fun `nothing to suggest without a title`() = assertEquals(emptyList<String>(), suggest(null))
}
