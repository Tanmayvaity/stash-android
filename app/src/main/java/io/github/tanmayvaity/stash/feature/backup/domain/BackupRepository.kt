package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import java.io.IOException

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

    /** Reads the document as text; throws [DocumentTooLargeException] if it is over [maxBytes]. */
    suspend fun read(uri: String, maxBytes: Long): String
}

/** The picked document is bigger than the caller allows, so it was not read into memory. */
class DocumentTooLargeException(val maxBytes: Long) : IOException("Document is larger than $maxBytes bytes")
