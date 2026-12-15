package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Writes every saved link to a user-picked file as JSON, CSV or a browser bookmarks file. */
class ExportLinksUseCase @Inject constructor(
    private val repository: BackupRepository,
    private val documents: DocumentStore,
    private val clock: Clock,
) {
    fun fileName(format: ExportFormat): String = "stash-links-${LocalDate.now(clock)}.${format.extension}"

    /** Returns how many links were written. */
    suspend operator fun invoke(format: ExportFormat, uri: String): Int {
        val links = repository.exportLinks()
        val text = when (format) {
            ExportFormat.Json -> BackupFormats.toJson(links, clock.instant())
            ExportFormat.Csv -> BackupFormats.toCsv(links)
            ExportFormat.Html -> BackupFormats.toBookmarksHtml(links)
        }
        documents.write(uri, text)
        return links.size
    }
}
