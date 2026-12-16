package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import java.time.Instant

/**
 * Short sample files, written by the same code that exports, so what the export and import
 * sheets show is exactly what Stash writes and reads.
 */
object FileExamples {
    private val sample = listOf(
        PortableLink(
            url = "https://developer.android.com/compose",
            title = "Jetpack Compose",
            description = "Android's UI toolkit",
            category = "Dev",
            tags = listOf("android", "ui"),
            savedAt = Instant.parse("2026-12-01T09:30:00Z"),
        ),
        PortableLink(
            url = "https://m3.material.io",
            title = "Material 3",
            category = "Design",
            savedAt = Instant.parse("2026-12-02T18:05:00Z"),
        ),
    )
    private val exportedAt = Instant.parse("2026-12-16T10:00:00Z")

    fun of(format: ExportFormat): String = when (format) {
        ExportFormat.Json -> BackupFormats.toJson(sample, exportedAt)
        ExportFormat.Csv -> BackupFormats.toCsv(sample)
        ExportFormat.Html -> BackupFormats.toBookmarksHtml(sample)
        ExportFormat.Markdown -> BackupFormats.toMarkdown(sample)
    }.trimEnd()

    fun of(format: ImportFormat): String =
        format.export?.let(::of) ?: sample.joinToString("\n") { it.url }
}
