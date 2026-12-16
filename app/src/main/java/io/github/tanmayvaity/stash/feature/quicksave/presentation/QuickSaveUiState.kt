package io.github.tanmayvaity.stash.feature.quicksave.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category

sealed interface QuickSaveStage {
    data object Sorting : QuickSaveStage

    /** Saved (or already saved, when [alreadySaved]) into [category]; null is Unsorted. */
    data class Saved(val category: Category?, val autoSorted: Boolean, val alreadySaved: Boolean) : QuickSaveStage

    data object NoLink : QuickSaveStage
}

data class QuickSaveUiState(
    val stage: QuickSaveStage = QuickSaveStage.Sorting,
    val title: String = "",
    val url: String = "",
    val domain: String = "",
    val categories: List<Category> = emptyList(),
    val changing: Boolean = false,
) {
    val heading: String
        get() = when (val s = stage) {
            QuickSaveStage.Sorting -> "Saving to Stash…"
            is QuickSaveStage.Saved -> if (s.alreadySaved) "Already in Stash" else "Saved to Stash"
            QuickSaveStage.NoLink -> "No link to save"
        }

    val letter: String get() = domain.firstOrNull()?.uppercase() ?: "#"
}
