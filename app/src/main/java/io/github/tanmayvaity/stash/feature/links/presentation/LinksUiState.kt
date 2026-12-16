package io.github.tanmayvaity.stash.feature.links.presentation

import io.github.tanmayvaity.stash.feature.browser.domain.model.LinkOpening
import androidx.compose.ui.graphics.Color
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout

data class LinksUiState(
    val query: String = "",
    val chips: List<FilterChipUi> = listOf(FilterChipUi(categoryId = null, label = "All", selected = true)),
    val groups: List<LinkGroupUi> = emptyList(),
    val totalLinks: Int = 0,
    val categoryCount: Int = 0,
    val autoSortEnabled: Boolean = true,
    val isLoading: Boolean = true,
    /** Link whose share sheet is open, if any. */
    val sharing: LinkItemUi? = null,
    /** Links ticked in selection mode (started by a long press). Empty when not selecting. */
    val selectedIds: Set<Long> = emptySet(),
    val layout: LinkLayout = LinkLayout.Cards,
    /** Every category, pinned or not, for the "Categories on home" chooser. */
    val categories: List<Category> = emptyList(),
) {
    val selecting: Boolean get() = selectedIds.isNotEmpty()

    val visibleIds: Set<Long> get() = groups.flatMapTo(mutableSetOf()) { g -> g.links.map { it.id } }

    val allSelected: Boolean get() = selecting && selectedIds.containsAll(visibleIds)

    val summary: String
        get() = buildString {
            append(if (totalLinks == 1) "1 link" else "$totalLinks links")
            append(" in ")
            append(if (categoryCount == 1) "1 category" else "$categoryCount categories")
            if (autoSortEnabled) append(", sorted for you")
        }

    val isEmpty: Boolean get() = !isLoading && groups.isEmpty()
}

/** A filter chip; [categoryId] null is the "All" chip. */
data class FilterChipUi(
    val categoryId: Long?,
    val label: String,
    val selected: Boolean,
    /** The chip's category, for its colour dot; null for "All". */
    val category: Category? = null,
)

data class LinkGroupUi(val group: DateGroup, val links: List<LinkItemUi>) {
    val label: String
        get() = when (group) {
            DateGroup.Today -> "Today"
            DateGroup.Yesterday -> "Yesterday"
            DateGroup.ThisWeek -> "This week"
            DateGroup.Earlier -> "Earlier"
        }
}

data class LinkItemUi(
    val id: Long,
    val title: String,
    val url: String,
    val domain: String,
    val time: String,
    val category: Category?,
    val autoSorted: Boolean,
    /** The page's preview picture; null when there is none or previews are turned off. */
    val imageUrl: String? = null,
) {
    val letter: String get() = domain.firstOrNull()?.uppercase() ?: "#"
}

sealed interface LinksEffect {
    data class CopyToClipboard(val text: String, val message: String) : LinksEffect
    data class SendMessage(val text: String) : LinksEffect
    data class ShareText(val text: String, val title: String) : LinksEffect
    data class OpenUrl(val url: String) : LinksEffect

    /** A short note for the snackbar. */
    data class Message(val text: String) : LinksEffect

    /** Links were moved to another category; the snackbar offers Undo. */
    data class Moved(val message: String) : LinksEffect

    /** Open in Stash's own browser screen. */
    data class OpenInApp(val url: String) : LinksEffect
    data class OfferClipboardLink(val url: String) : LinksEffect

    /** Links were deleted; the screen offers Undo. */
    data class Deleted(val message: String) : LinksEffect
}

/** The screen effect that carries out a decided [LinkOpening]. */
fun LinkOpening.toEffect(): LinksEffect = when (this) {
    is LinkOpening.InApp -> LinksEffect.OpenInApp(url)
    is LinkOpening.External -> LinksEffect.OpenUrl(url)
}
