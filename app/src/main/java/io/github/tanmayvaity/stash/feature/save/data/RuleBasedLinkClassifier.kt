package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import javax.inject.Inject

/**
 * Sorts links without AI:
 * 1. A site rule for the link's domain (or a parent domain) always wins.
 * 2. Otherwise each category is scored: a known site for it counts 3, each matching word in the
 *    title, description or page keywords counts 1, and the category's own name counts 2.
 * The best score wins; 3 or more is a strong match, 1–2 a weak one, 0 means Unsorted.
 */
class RuleBasedLinkClassifier @Inject constructor(
    private val siteRules: SiteRuleRepository,
) : LinkClassifier {

    override suspend fun classify(link: LinkToClassify, categories: List<Category>): CategorySuggestion? {
        val domain = link.domain.lowercase()
        siteRules.getRules()
            .filter { domain.matchesSite(it.domain) }
            .maxByOrNull { it.domain.length }
            ?.let { rule ->
                return CategorySuggestion(
                    category = rule.category,
                    strength = MatchStrength.Strong,
                    reason = "Your site rule sends ${rule.domain} here.",
                    fromSiteRule = true,
                )
            }

        val text = listOfNotNull(link.title, link.description, link.keywords.joinToString(" "))
            .joinToString(" ")
            .lowercase()
        val tokens = TOKEN.findAll(text).map { it.value }.toSet()

        return categories
            .map { category -> score(category, domain, text, tokens) }
            .filter { it.points > 0 }
            .maxByOrNull { it.points }
            ?.let { best ->
                CategorySuggestion(
                    category = best.category,
                    strength = if (best.points >= STRONG) MatchStrength.Strong else MatchStrength.Weak,
                    reason = best.reason(),
                )
            }
    }

    private class Score(val category: Category, val siteMatch: Boolean, val words: List<String>, val points: Int) {
        fun reason(): String {
            val quoted = words.take(2).joinToString(" and ") { "“${it.replaceFirstChar(Char::titlecase)}”" }
            return when {
                siteMatch && words.isNotEmpty() -> "Matched from the site and words like $quoted."
                siteMatch -> "Matched from the site."
                else -> "Matched from words like $quoted."
            }
        }
    }

    private fun score(category: Category, domain: String, text: String, tokens: Set<String>): Score {
        val hint = CategoryHints.forCategory(category.name)
        val siteMatch = hint?.domains?.any { domain.matchesSite(it) } == true
        val name = category.name.trim().lowercase()
        val words = buildList {
            if (name.isNotEmpty() && text.containsWord(name, tokens)) add(name)
            hint?.words?.forEach { word -> if (word != name && text.containsWord(word, tokens)) add(word) }
        }
        val points = (if (siteMatch) SITE_POINTS else 0) +
            words.size + (if (name in words) NAME_BONUS else 0)
        return Score(category, siteMatch, words, points)
    }

    private fun String.matchesSite(site: String): Boolean {
        val s = site.lowercase().removePrefix("www.")
        return this == s || endsWith(".$s")
    }

    /** Single words must match a whole token; phrases (with spaces) are matched as text. */
    private fun String.containsWord(word: String, tokens: Set<String>): Boolean =
        if (' ' in word) contains(word) else word in tokens

    private companion object {
        val TOKEN = Regex("[\\p{L}\\p{N}][\\p{L}\\p{N}+#-]*")
        const val SITE_POINTS = 3
        const val NAME_BONUS = 1
        const val STRONG = 3
    }
}
