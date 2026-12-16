package io.github.tanmayvaity.stash.feature.backup.domain.model

/** The kinds of file Stash can import; the first four are also export formats. */
enum class ImportFormat(val extension: String, val label: String, val export: ExportFormat?) {
    Json("json", "JSON", ExportFormat.Json),
    Csv("csv", "CSV", ExportFormat.Csv),
    Html("html", "HTML bookmarks", ExportFormat.Html),
    Markdown("md", "Markdown", ExportFormat.Markdown),
    PlainText("txt", "Plain text", null),
}
