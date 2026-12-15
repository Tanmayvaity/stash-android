package io.github.tanmayvaity.stash.feature.links.domain.model

/** Which links the home screen shows. */
sealed interface LinkFilter {
    data object All : LinkFilter
    data class InCategory(val categoryId: Long) : LinkFilter
}
