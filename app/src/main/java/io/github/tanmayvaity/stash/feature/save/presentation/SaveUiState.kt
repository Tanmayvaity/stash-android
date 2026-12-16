package io.github.tanmayvaity.stash.feature.save.presentation

import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.UNSORTED_LABEL
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength

enum class LookupStatus { Empty, Loading, Ready, Invalid }

data class SaveUiState(
    val input: String = "",
    val pasted: Boolean = false,
    val status: LookupStatus = LookupStatus.Empty,
    val preview: PreviewUi? = null,
    val categories: List<Category> = emptyList(),
    val suggestion: SuggestionUi? = null,
    /** Chosen category; null saves the link as Unsorted. */
    val selectedCategoryId: Long? = null,
    val tags: List<String> = emptyList(),
    /** Category name of the existing copy when this URL is already saved. */
    val duplicateOf: String? = null,
    val isSaving: Boolean = false,
) {
    val selectedCategory: Category? get() = categories.find { it.id == selectedCategoryId }

    val suggestedSelected: Boolean
        get() = suggestion != null && suggestion.category.id == selectedCategoryId

    /** Categories offered under "Or move it to": everything except the suggestion. */
    val otherCategories: List<Category>
        get() = categories.filter { it.id != suggestion?.category?.id }

    val canSave: Boolean get() = status == LookupStatus.Ready && duplicateOf == null && !isSaving

    val saveLabel: String
        get() = when {
            duplicateOf != null -> "Already saved"
            else -> "Save to ${selectedCategory?.name ?: UNSORTED_LABEL}"
        }

    val statusText: String?
        get() = when (status) {
            LookupStatus.Empty -> null
            LookupStatus.Loading -> "Looking up the page…"
            LookupStatus.Invalid -> "That doesn't look like a web link"
            LookupStatus.Ready -> when {
                duplicateOf != null -> "Already saved in $duplicateOf"
                preview?.fetched == true -> if (pasted) "Pasted from clipboard · preview fetched" else "Preview fetched"
                else -> if (pasted) "Pasted from clipboard" else "No preview for this page"
            }
        }
}

data class PreviewUi(
    val domain: String,
    val title: String,
    val description: String?,
    val readingMinutes: Int?,
    val fetched: Boolean,
    val imageUrl: String? = null,
) {
    val letter: String get() = domain.firstOrNull()?.uppercase() ?: "#"
}

data class SuggestionUi(val category: Category, val strength: MatchStrength, val reason: String, val fromSiteRule: Boolean) {
    val label: String
        get() = when {
            fromSiteRule -> "Site rule"
            strength == MatchStrength.Strong -> "Suggested · strong match"
            else -> "Suggested · possible match"
        }
}

sealed interface SaveEffect {
    data class Saved(val message: String) : SaveEffect
    data class Message(val text: String) : SaveEffect
}
