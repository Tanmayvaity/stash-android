package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.core.domain.model.Link
import kotlinx.coroutines.flow.Flow

interface LinkRepository {
    /** All saved links, newest first. */
    fun observeLinks(): Flow<List<Link>>

    fun observeLinkCount(): Flow<Int>

    suspend fun getLink(id: Long): Link?

    suspend fun deleteLink(id: Long)

    /** Deletes the links with [ids] and returns them as they were, so they can be put back. */
    suspend fun deleteLinks(ids: Set<Long>): List<Link>

    /** Puts deleted [links] back with their ids, dates and categories. */
    suspend fun restoreLinks(links: List<Link>)

    suspend fun deleteAllLinks()
}
