package io.github.tanmayvaity.stash.feature.backup.domain.model

import java.time.Instant

enum class ExportFormat(val extension: String, val mimeType: String, val label: String) {
    Json("json", "application/json", "JSON"),
    Csv("csv", "text/csv", "CSV"),
    Html("html", "text/html", "HTML bookmarks"),
    Markdown("md", "text/markdown", "Markdown"),
}

/** A link as written to or read from a backup file. [category] is a category name. */
data class PortableLink(
    val url: String,
    val title: String,
    val description: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
    val savedAt: Instant? = null,
    val autoSorted: Boolean = false,
    val imageUrl: String? = null,
)

data class ImportSummary(val imported: Int, val skipped: Int, val newCategories: Int) {
    val message: String
        get() = buildString {
            append(if (imported == 1) "Imported 1 link" else "Imported $imported links")
            if (skipped > 0) append(", skipped $skipped already saved")
            if (newCategories > 0) append(if (newCategories == 1) ", added 1 category" else ", added $newCategories categories")
        }
}

/** What an import did: counts for the summary, and the new links that landed in Unsorted. */
data class ImportedLinks(
    val imported: Int,
    val skipped: Int,
    val newCategories: Int,
    val unsorted: List<UnsortedImport> = emptyList(),
)

/** A newly imported link with no category yet, which auto-sort can still file. */
data class UnsortedImport(
    val id: Long,
    val url: String,
    val domain: String,
    val title: String,
    val description: String?,
)

/** Where sorting of imported links is at. */
sealed interface ImportSortState {
    data object Idle : ImportSortState

    data class Running(val done: Int, val total: Int, val sorted: Int) : ImportSortState

    data class Finished(val sorted: Int, val leftUnsorted: Int) : ImportSortState
}
