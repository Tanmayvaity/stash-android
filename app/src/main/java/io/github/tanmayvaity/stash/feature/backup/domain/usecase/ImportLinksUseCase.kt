package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentTooLargeException
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSummary
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.model.UnsortedImport
import javax.inject.Inject

sealed interface ImportResult {
    /** [unsorted] are the new links that got no category from the file, for auto-sort to file. */
    data class Done(val summary: ImportSummary, val unsorted: List<UnsortedImport> = emptyList()) : ImportResult
    data object NothingFound : ImportResult
    data object Unreadable : ImportResult
    data object TooLarge : ImportResult
    data object NotALinksFile : ImportResult
}

/** Larger than any real list of links (10,000 links in a Stash backup is about 3 MB). */
const val MAX_IMPORT_BYTES: Long = 10L * 1024 * 1024
private const val MAX_TITLE = 300
private const val MAX_DESCRIPTION = 1_000

/**
 * Imports links from a Stash JSON backup, a CSV file, a browser bookmarks export, or Markdown.
 * Stash backups bring their categories along; browser folders only map onto categories that
 * already exist, so a big bookmarks file doesn't flood Stash with folders.
 */
class ImportLinksUseCase @Inject constructor(
    private val repository: BackupRepository,
    private val documents: DocumentStore,
) {
    suspend operator fun invoke(uri: String): ImportResult {
        val text = runCatching { documents.read(uri, MAX_IMPORT_BYTES) }.getOrElse { e ->
            return if (e is DocumentTooLargeException) ImportResult.TooLarge else ImportResult.Unreadable
        }
        return import(text)
    }

    internal suspend fun import(text: String): ImportResult {
        if (looksBinary(text)) return ImportResult.NotALinksFile
        val trimmed = text.trimStart('﻿', ' ', '\n', '\r', '\t')
        val (links, createCategories) = runCatching {
            when {
                trimmed.startsWith("{") -> BackupFormats.fromJson(trimmed) to true
                trimmed.startsWith("<") -> BackupFormats.fromBookmarksHtml(trimmed) to false
                BackupFormats.looksLikeMarkdown(trimmed) -> BackupFormats.fromMarkdown(trimmed) to true
                else -> BackupFormats.fromCsv(trimmed) to true
            }
        }.getOrElse { return ImportResult.Unreadable }
        val valid = links.filter { it.isWebLink() }.distinctBy { it.url }.map { it.capped() }
        if (valid.isEmpty()) return ImportResult.NothingFound
        val result = repository.importLinks(valid, createCategories)
        return ImportResult.Done(ImportSummary(result.imported, result.skipped, result.newCategories), result.unsorted)
    }

    /** Images, PDFs, archives: null bytes or mostly undecodable characters near the start. */
    private fun looksBinary(text: String): Boolean {
        val head = text.take(4_096)
        if (head.isEmpty()) return false
        if ('\u0000' in head) return true
        val junk = head.count { it == '\uFFFD' || (it.isISOControl() && it !in "\n\r\t\u000C") }
        return junk * 10 > head.length
    }

    /** Keeps oversized titles and descriptions (base64 junk, pasted pages) from bloating rows. */
    private fun PortableLink.capped() = copy(
        title = title.take(MAX_TITLE),
        description = description?.take(MAX_DESCRIPTION),
    )

    private fun PortableLink.isWebLink() = url.startsWith("http://", true) || url.startsWith("https://", true)
}
