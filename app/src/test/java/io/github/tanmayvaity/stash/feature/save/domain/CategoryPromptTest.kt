package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryPromptTest {
    private val dev = Category(1, "Dev", 0, "code")
    private val ai = Category(2, "AI", 1, "bot")
    private val reading = Category(5, "Reading list", 4, "book")
    private val categories = listOf(dev, ai, reading)

    @Test
    fun promptListsCategoriesAndTheLink() {
        val prompt = CategoryPrompt.build(
            LinkToClassify("https://arxiv.org/abs/1", "arxiv.org", "Attention\nis all you need", null, listOf("transformers")),
            categories,
        )
        assertTrue(prompt.contains("Categories: Dev, AI, Reading list"))
        assertTrue(prompt.contains("Title: Attention is all you need"))
        assertTrue(prompt.contains("Keywords: transformers"))
        assertTrue(prompt.endsWith("Category:"))
    }

    @Test
    fun exactAndDecoratedAnswersMatch() {
        assertEquals(ai, CategoryPrompt.parse("AI", categories))
        assertEquals(ai, CategoryPrompt.parse(" **ai**.\n", categories))
        assertEquals(reading, CategoryPrompt.parse("Category: \"Reading list\"", categories))
        assertEquals(dev, CategoryPrompt.parse("Dev, since it is a GitHub repo", categories))
    }

    @Test
    fun noneUnknownAndAmbiguousAnswersAreRejected() {
        assertNull(CategoryPrompt.parse("None", categories))
        assertNull(CategoryPrompt.parse("Cooking", categories))
        assertNull(CategoryPrompt.parse("AI or Dev", categories))
        assertNull(CategoryPrompt.parse("", categories))
        // "Dev" inside another word is not a match.
        assertNull(CategoryPrompt.parse("Developers", categories))
    }
}
