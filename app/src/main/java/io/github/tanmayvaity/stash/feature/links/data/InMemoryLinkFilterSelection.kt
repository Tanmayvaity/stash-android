package io.github.tanmayvaity.stash.feature.links.data

import io.github.tanmayvaity.stash.feature.links.domain.LinkFilterSelection
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryLinkFilterSelection @Inject constructor() : LinkFilterSelection {
    private val state = MutableStateFlow<LinkFilter>(LinkFilter.All)
    override val filter: StateFlow<LinkFilter> = state.asStateFlow()

    override fun select(filter: LinkFilter) {
        state.value = filter
    }
}
