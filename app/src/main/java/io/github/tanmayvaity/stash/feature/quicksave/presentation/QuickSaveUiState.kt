package io.github.tanmayvaity.stash.feature.quicksave.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category

sealed interface QuickSaveStage {
    /** Reading the page and picking a category; nothing is saved yet. */
    data object Sorting : QuickSaveStage

    /**
     * Ready to save into [category] (null is Unsorted). Nothing is written until the user taps
     * Save. When [alreadySaved] the link was in Stash before sharing and [category] is where it is.
     */
    data class Ready(val category: Category?, val autoSorted: Boolean, val alreadySaved: Boolean) : QuickSaveStage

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
            QuickSaveStage.Sorting -> "Save to Stash"
            is QuickSaveStage.Ready -> if (s.alreadySaved) "Already in Stash" else "Save to Stash"
            QuickSaveStage.NoLink -> "No link to save"
        }

    /** The main button: Save for a new link, Done when there is nothing to save. */
    val confirmLabel: String
        get() = if ((stage as? QuickSaveStage.Ready)?.alreadySaved == false || stage == QuickSaveStage.Sorting) "Save" else "Done"

    val letter: String get() = domain.firstOrNull()?.uppercase() ?: "#"
}
