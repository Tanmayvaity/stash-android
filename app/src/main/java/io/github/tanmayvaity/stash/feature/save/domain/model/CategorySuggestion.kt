package io.github.tanmayvaity.stash.feature.save.domain.model

import io.github.tanmayvaity.stash.core.domain.model.Category

enum class MatchStrength { Strong, Weak }

/** A category picked for a new link, how sure the classifier is, and why. */
data class CategorySuggestion(
    val category: Category,
    val strength: MatchStrength,
    val reason: String,
    /** True when a site rule decided it (site rules skip auto-sorting). */
    val fromSiteRule: Boolean = false,
)
