package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink

interface BackupRepository {
    /** Every saved link with its category name, newest first. */
    suspend fun exportLinks(): List<PortableLink>

    /**
     * Saves [links] (category names are resolved to ids, creating missing categories when
     * [createCategories] is true, else leaving those links Unsorted). Links whose URL is already
     * saved are skipped. Returns how many were imported, skipped and created.
     */
    suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean): Triple<Int, Int, Int>
}

/** Reads and writes user-picked documents (Storage Access Framework URIs). */
interface DocumentStore {
    suspend fun write(uri: String, text: String)

    suspend fun read(uri: String): String
}
