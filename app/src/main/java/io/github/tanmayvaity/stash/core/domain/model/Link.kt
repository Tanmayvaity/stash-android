package io.github.tanmayvaity.stash.core.domain.model

import java.time.Instant

/** A saved link. [category] is null when the link is Unsorted. */
data class Link(
    val id: Long,
    val url: String,
    val title: String,
    val description: String?,
    val domain: String,
    val category: Category?,
    val autoSorted: Boolean,
    val tags: List<String>,
    val savedAt: Instant,
    /** The page's preview picture, when known. */
    val imageUrl: String? = null,
)
