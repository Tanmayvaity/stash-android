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

    /**
     * Moves the links with [ids] to [categoryId] (null is Unsorted) as a choice made by hand, so
     * they're no longer marked auto-sorted. Returns them as they were, so the move can be undone.
     */
    suspend fun moveLinks(ids: Set<Long>, categoryId: Long?): List<Link>

    /** Gives each of [links] back the category and auto-sorted mark it has in the list. */
    suspend fun restoreCategories(links: List<Link>)

    suspend fun deleteAllLinks()

    /** Up to [limit] links whose page was never checked for a picture, newest first. */
    suspend fun linksNeedingPicture(limit: Int): List<Link>

    /** Records the page picture found for a link; null means it has none. Either way it is not checked again. */
    suspend fun setPicture(id: Long, imageUrl: String?)
}
