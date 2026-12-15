package io.github.tanmayvaity.stash.feature.save.domain.model

data class LinkToClassify(
    val url: String,
    val domain: String,
    val title: String?,
    val description: String?,
    val keywords: List<String> = emptyList(),
)
