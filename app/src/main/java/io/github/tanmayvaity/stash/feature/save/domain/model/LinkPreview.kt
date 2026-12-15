package io.github.tanmayvaity.stash.feature.save.domain.model

/** What a page says about itself, used to fill in the preview card and help sorting. */
data class LinkPreview(
    val title: String?,
    val description: String?,
    val siteName: String?,
    /** Estimated reading time, when the page has enough text to tell. */
    val readingMinutes: Int?,
    /** Lower-cased page keywords (meta keywords and article tags). */
    val keywords: List<String> = emptyList(),
)
