package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import javax.inject.Inject

/**
 * Moves links to another category by hand (null is Unsorted). They lose their auto-sorted mark.
 * Returns the links as they were, for [UndoMoveLinksUseCase].
 */
class MoveLinksUseCase @Inject constructor(private val repository: LinkRepository) {
    suspend operator fun invoke(ids: Set<Long>, categoryId: Long?): List<Link> = repository.moveLinks(ids, categoryId)
}

/** Puts moved links back in the categories they came from, auto-sorted marks included. */
class UndoMoveLinksUseCase @Inject constructor(private val repository: LinkRepository) {
    suspend operator fun invoke(before: List<Link>) {
        if (before.isNotEmpty()) repository.restoreCategories(before)
    }
}
