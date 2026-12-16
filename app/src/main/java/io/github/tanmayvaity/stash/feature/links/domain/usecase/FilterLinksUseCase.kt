package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.orUnsortedId
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import javax.inject.Inject

/**
 * Keeps links in the chosen category whose title, domain, URL, category or tags contain every
 * word of [query] (case-insensitive).
 */
class FilterLinksUseCase @Inject constructor() {
    operator fun invoke(links: List<Link>, filter: LinkFilter, query: String): List<Link> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return links.filter { link ->
            val inFilter = when (filter) {
                LinkFilter.All -> true
                is LinkFilter.InCategory -> link.category?.id.orUnsortedId() == filter.categoryId
            }
            inFilter && (words.isEmpty() || link.searchText().let { text -> words.all { it in text } })
        }
    }

    private fun Link.searchText(): String =
        listOfNotNull(title, domain, url, category?.name ?: Category.UNSORTED_NAME, tags.joinToString(" ")).joinToString(" ").lowercase()
}
