package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSummary
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import javax.inject.Inject

sealed interface ImportResult {
    data class Done(val summary: ImportSummary) : ImportResult
    data object NothingFound : ImportResult
    data object Unreadable : ImportResult
}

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
        val text = runCatching { documents.read(uri) }.getOrElse { return ImportResult.Unreadable }
        return import(text)
    }

    internal suspend fun import(text: String): ImportResult {
        val trimmed = text.trimStart('﻿', ' ', '\n', '\r', '\t')
        val (links, createCategories) = runCatching {
            when {
                trimmed.startsWith("{") -> BackupFormats.fromJson(trimmed) to true
                trimmed.startsWith("<") -> BackupFormats.fromBookmarksHtml(trimmed) to false
                BackupFormats.looksLikeMarkdown(trimmed) -> BackupFormats.fromMarkdown(trimmed) to true
                else -> BackupFormats.fromCsv(trimmed) to true
            }
        }.getOrElse { return ImportResult.Unreadable }
        val valid = links.filter { it.isWebLink() }.distinctBy { it.url }
        if (valid.isEmpty()) return ImportResult.NothingFound
        val (imported, skipped, created) = repository.importLinks(valid, createCategories)
        return ImportResult.Done(ImportSummary(imported, skipped, created))
    }

    private fun PortableLink.isWebLink() = url.startsWith("http://", true) || url.startsWith("https://", true)
}
