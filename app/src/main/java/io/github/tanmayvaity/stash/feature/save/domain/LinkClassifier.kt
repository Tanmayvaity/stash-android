package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify

/**
 * Picks a category for a new link. The app uses the on-device model when the phone has one and
 * site rules plus keywords otherwise; another provider can be added as one more implementation.
 * Returns null when nothing fits, so the link goes to Unsorted.
 */
interface LinkClassifier {
    suspend fun classify(link: LinkToClassify, categories: List<Category>): CategorySuggestion?
}
