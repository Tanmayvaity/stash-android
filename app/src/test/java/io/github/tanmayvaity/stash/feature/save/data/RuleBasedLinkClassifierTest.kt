package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.core.model.SiteRule
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleBasedLinkClassifierTest {
    private val dev = Category(1, "Dev", 0, "code")
    private val ai = Category(2, "AI", 1, "bot")
    private val videos = Category(4, "Videos", 3, "play")
    private val recipes = Category(7, "Recipes", 4, "folder")
    private val categories = listOf(dev, ai, videos, recipes)

    private fun classifier(vararg rules: SiteRule) = RuleBasedLinkClassifier(
        object : SiteRuleRepository {
            override fun observeRules() = flowOf(rules.toList())
            override suspend fun getRules() = rules.toList()
        },
    )

    private fun link(domain: String, title: String?, description: String? = null) =
        LinkToClassify("https://$domain/x", domain, title, description)

    @Test
    fun `site rules win and cover subdomains`() = runTest {
        val result = classifier(SiteRule(1, "youtube.com", videos))
            .classify(link("m.youtube.com", "Rust ownership, explained"), categories)!!
        assertEquals(videos, result.category)
        assertTrue(result.fromSiteRule)
        assertEquals(MatchStrength.Strong, result.strength)
    }

    @Test
    fun `known site plus words is a strong match with a reason`() = runTest {
        val result = classifier().classify(
            link("blog.example.dev", "Build a key-value store in Rust, part 1"),
            categories,
        )!!
        assertEquals(dev, result.category)
        assertEquals(MatchStrength.Weak, result.strength)
        assertEquals("Matched from words like “Rust” and “Key-value”.", result.reason)

        val strong = classifier().classify(link("github.com", "A memory allocator in Rust"), categories)!!
        assertEquals(dev, strong.category)
        assertEquals(MatchStrength.Strong, strong.strength)
        assertEquals("Matched from the site and words like “Rust” and “Allocator”.", strong.reason)
    }

    @Test
    fun `ai words beat nothing`() = runTest {
        val result = classifier().classify(link("blog.example.ai", "A practical guide to KV-cache quantization"), categories)!!
        assertEquals(ai, result.category)
    }

    @Test
    fun `custom categories match on their own name`() = runTest {
        val result = classifier().classify(link("food.example", "Five weeknight recipes"), categories)!!
        assertEquals(recipes, result.category)
        assertEquals(MatchStrength.Weak, result.strength)
        assertEquals("Matched from words like “Recipes”.", result.reason)
    }

    @Test
    fun `nothing fits returns null`() = runTest {
        assertNull(classifier().classify(link("example.org", "Hello there"), categories))
    }
}
