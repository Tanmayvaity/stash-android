package io.github.tanmayvaity.stash.feature.save.domain.model

/** Everything needed to save a link. A null [categoryId] saves it as Unsorted. */
data class NewLink(
    val url: String,
    val domain: String,
    val title: String,
    val description: String?,
    val categoryId: Long?,
    val autoSorted: Boolean,
    val tags: List<String>,
)
