package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify

/**
 * The prompt a small on-device model gets to pick a category, and the parser for its answer.
 * Small models drift, so the answer is only accepted when it names exactly one of the user's
 * categories; anything else counts as "no answer" and the rule-based result is used instead.
 */
object CategoryPrompt {
    const val MAX_OUTPUT_TOKENS = 12
    private const val NONE = "None"
    private const val MAX_FIELD = 300

    fun build(link: LinkToClassify, categories: List<Category>): String = buildString {
        appendLine("You sort saved web links into the user's categories.")
        appendLine("Reply with exactly one category name from the list, or $NONE if none fits well. Reply with the name only.")
        appendLine()
        appendLine("Categories: ${categories.joinToString(", ") { it.name }}")
        appendLine()
        appendLine("Link: ${link.url.take(MAX_FIELD)}")
        appendLine("Site: ${link.domain}")
        link.title?.takeIf { it.isNotBlank() }?.let { appendLine("Title: ${it.oneLine()}") }
        link.description?.takeIf { it.isNotBlank() }?.let { appendLine("Description: ${it.oneLine()}") }
        if (link.keywords.isNotEmpty()) appendLine("Keywords: ${link.keywords.take(10).joinToString(", ")}")
        appendLine()
        append("Category:")
    }

    /** The category the answer names, or null for "none" and for answers that don't match. */
    fun parse(answer: String, categories: List<Category>): Category? {
        val line = answer.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() } ?: return null
        val cleaned = line
            .removePrefix("Category:").removePrefix("category:")
            .trim { it.isWhitespace() || it in "*`\"'“”‘’.:-[]()" }
        if (cleaned.equals(NONE, ignoreCase = true)) return null
        categories.firstOrNull { it.name.equals(cleaned, ignoreCase = true) }?.let { return it }
        // Tolerate "Dev." or "Dev, because..." but not answers naming several categories.
        val named = categories.filter { cat -> Regex("(?i)(^|\\W)${Regex.escape(cat.name)}(\\W|$)").containsMatchIn(line) }
        return named.singleOrNull()
    }

    private fun String.oneLine() = replace(Regex("\\s+"), " ").trim().take(MAX_FIELD)
}
