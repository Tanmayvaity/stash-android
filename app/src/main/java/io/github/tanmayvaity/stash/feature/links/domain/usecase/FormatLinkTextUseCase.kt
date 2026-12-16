package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import javax.inject.Inject

/**
 * Text written to the clipboard or shared for a link:
 * `https://…`, `[Title](https://…)` or `Title — https://…`, optionally followed by a
 * "Saved in <category>" line.
 */
class FormatLinkTextUseCase @Inject constructor() {
    operator fun invoke(
        title: String,
        url: String,
        format: CopyFormat,
        categoryName: String? = null,
        includeCategory: Boolean = false,
    ): String {
        val cleanTitle = title.trim().ifEmpty { url }
        val main = when (format) {
            CopyFormat.Url -> url
            CopyFormat.Markdown -> "[${cleanTitle.escapeMarkdown()}]($url)"
            CopyFormat.TitleAndUrl -> if (cleanTitle == url) url else "$cleanTitle — $url"
        }
        return if (includeCategory && !categoryName.isNullOrBlank()) "$main\nSaved in $categoryName" else main
    }

    private fun String.escapeMarkdown(): String = replace("[", "\\[").replace("]", "\\]")
}
