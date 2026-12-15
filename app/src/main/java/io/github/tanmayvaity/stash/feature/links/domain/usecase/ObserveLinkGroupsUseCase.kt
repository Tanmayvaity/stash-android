package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Saved links matching the filter and search query, grouped by date. */
class ObserveLinkGroupsUseCase @Inject constructor(
    private val repository: LinkRepository,
    private val filterLinks: FilterLinksUseCase,
    private val groupByDate: GroupLinksByDateUseCase,
) {
    operator fun invoke(filter: Flow<LinkFilter>, query: Flow<String>): Flow<List<LinkGroup>> =
        combine(repository.observeLinks(), filter, query) { links, f, q ->
            groupByDate(filterLinks(links, f, q))
        }
}
