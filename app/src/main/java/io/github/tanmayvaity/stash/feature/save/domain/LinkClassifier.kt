package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.core.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify

/**
 * Picks a category for a new link. The current implementation uses site rules and keywords;
 * AI-backed classifiers (on-device or a provider of the user's choice) can implement this later.
 * Returns null when nothing fits, so the link goes to Unsorted.
 */
interface LinkClassifier {
    suspend fun classify(link: LinkToClassify, categories: List<Category>): CategorySuggestion?
}
