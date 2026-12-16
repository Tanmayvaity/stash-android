package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink

interface SaveRepository {
    suspend fun findByUrl(url: String): Link?

    /** Saves [link] and returns its id. */
    suspend fun save(link: NewLink): Long

    /** Moves an already saved link to another category (null = Unsorted). */
    suspend fun moveToCategory(linkId: Long, categoryId: Long?)
}
