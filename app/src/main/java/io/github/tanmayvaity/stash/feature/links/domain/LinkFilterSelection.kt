package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import kotlinx.coroutines.flow.StateFlow

/**
 * The category filter on the links screen. Shared so other screens (such as Categories) can
 * open the links screen already filtered.
 */
interface LinkFilterSelection {
    val filter: StateFlow<LinkFilter>

    fun select(filter: LinkFilter)
}
