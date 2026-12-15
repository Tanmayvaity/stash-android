package io.github.tanmayvaity.stash.feature.save.domain.usecase

import javax.inject.Inject

/**
 * Suggests up to [max] short tags for a link: page keywords first, then the most telling words
 * of the title (no stop words, numbers or very short words).
 */
class SuggestTagsUseCase @Inject constructor() {
    operator fun invoke(title: String?, keywords: List<String> = emptyList(), max: Int = 3): List<String> {
        val fromKeywords = keywords.map { it.toTag() }.filter { it.isUseful() }
        val fromTitle = WORD.findAll(title.orEmpty().lowercase())
            .map { it.value.toTag() }
            .filter { it.isUseful() }
            .toList()
        return (fromKeywords + fromTitle).distinct().take(max)
    }

    private fun String.toTag() = trim().lowercase().replace(Regex("\\s+"), "-").trim('-', '#')

    private fun String.isUseful() = length in 3..24 && this !in STOP_WORDS && !all { it.isDigit() }

    private companion object {
        val WORD = Regex("[\\p{L}\\p{N}][\\p{L}\\p{N}+#-]*")
        val STOP_WORDS = setOf(
            "the", "and", "for", "with", "you", "your", "are", "how", "what", "why", "when", "who", "this",
            "that", "from", "into", "part", "step", "about", "all", "can", "its", "not", "but", "one", "two",
            "new", "via", "out", "our", "get", "use", "using", "make", "build", "guide", "intro", "introduction",
            "actually", "explained", "help", "need", "best", "more", "than", "just", "like", "without", "write",
            "writing", "will", "has", "have", "was", "were", "they", "them", "their", "there", "here", "these",
            "those", "some", "any", "each", "every", "also", "only", "over", "under", "then", "once", "practical",
        )
    }
}
