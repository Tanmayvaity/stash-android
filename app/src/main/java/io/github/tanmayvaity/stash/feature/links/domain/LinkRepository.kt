package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.core.model.Link
import kotlinx.coroutines.flow.Flow

interface LinkRepository {
    /** All saved links, newest first. */
    fun observeLinks(): Flow<List<Link>>

    fun observeLinkCount(): Flow<Int>

    suspend fun getLink(id: Long): Link?

    suspend fun deleteLink(id: Long)

    suspend fun deleteAllLinks()
}
