package io.github.tanmayvaity.stash.feature.links.presentation.move

import kotlinx.coroutines.flow.first
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.core.domain.model.orUnsortedId
import io.github.tanmayvaity.stash.core.domain.model.toStoredCategoryId
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.MoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.UndoMoveLinksUseCase
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The Move to… sheet: which links, the category they share (if any) and the one picked. */
data class MoveSheetUi(
    val ids: Set<Long>,
    /** The category every link is in now (Unsorted's id for none); null when they differ. */
    val currentId: Long?,
    /** The category picked in the sheet; starts at [currentId]. */
    val pickedId: Long?,
) {
    val count: Int get() = ids.size

    /** Move only once a category the links aren't all in already is picked. */
    val canMove: Boolean get() = pickedId != null && pickedId != currentId

    val title: String get() = if (count == 1) "Move to…" else "Move $count links to…"
}

/**
 * Moving links between categories by hand, shared by the home and category screens. Moving clears
 * the auto-sorted mark; Undo puts the old categories and marks back.
 */
class LinkMoving @Inject constructor(
    private val moveLinks: MoveLinksUseCase,
    private val undoMoveLinks: UndoMoveLinksUseCase,
    private val createCategory: CreateCategoryUseCase,
    private val observeCategories: ObserveCategoriesUseCase,
) {
    private val _sheet = MutableStateFlow<MoveSheetUi?>(null)
    val sheet: StateFlow<MoveSheetUi?> = _sheet.asStateFlow()

    private var lastMove: List<Link> = emptyList()

    /** Opens the sheet for [links], with their shared category picked. */
    fun start(links: List<LinkItemUi>) {
        if (links.isEmpty()) return
        val current = links.map { it.category?.id.orUnsortedId() }.distinct().singleOrNull()
        _sheet.value = MoveSheetUi(links.mapTo(mutableSetOf()) { it.id }, current, current)
    }

    fun pick(categoryId: Long) = _sheet.update { it?.copy(pickedId = categoryId) }

    fun dismiss() {
        _sheet.value = null
    }

    /**
     * Makes a category from the sheet and picks it. Returns a message to show when the name
     * can't be used.
     */
    suspend fun create(name: String, colorIndex: Int, colorArgb: Int?): String? =
        when (val result = createCategory(name, colorIndex = colorIndex, colorArgb = colorArgb)) {
            is CreateCategoryResult.Created -> { pick(result.category.id); null }
            is CreateCategoryResult.AlreadyExists -> { pick(result.category.id); null }
            CreateCategoryResult.BlankName -> "Give the category a name"
            CreateCategoryResult.TooLong -> "Keep the name under ${CreateCategoryUseCase.MAX_LENGTH} characters"
        }

    /**
     * Moves the links to the picked category and closes the sheet. Returns the confirmation,
     * like "Moved 3 links to Dev", or null when there was nothing to move.
     */
    suspend fun confirm(): String? {
        val sheet = _sheet.value ?: return null
        _sheet.value = null
        val target = sheet.pickedId?.takeIf { sheet.canMove } ?: return null
        lastMove = moveLinks(sheet.ids, target.toStoredCategoryId())
        val name = observeCategories().first().find { it.id == target }?.name
        val count = if (sheet.count == 1) "" else " ${sheet.count} links"
        return if (name == null) "Moved$count" else "Moved$count to $name"
    }

    /** Puts the last moved links back where they were. */
    fun undo(scope: CoroutineScope) {
        val before = lastMove
        lastMove = emptyList()
        scope.launch { undoMoveLinks(before) }
    }
}
