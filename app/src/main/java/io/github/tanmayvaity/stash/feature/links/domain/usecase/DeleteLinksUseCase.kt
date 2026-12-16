package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import javax.inject.Inject

/** Deletes several links at once and returns them, so the deletion can be undone. */
class DeleteLinksUseCase @Inject constructor(private val repository: LinkRepository) {
    suspend operator fun invoke(ids: Set<Long>): List<Link> = repository.deleteLinks(ids)
}

/** Puts links back after [DeleteLinksUseCase], for Undo. */
class RestoreLinksUseCase @Inject constructor(private val repository: LinkRepository) {
    suspend operator fun invoke(links: List<Link>) {
        if (links.isNotEmpty()) repository.restoreLinks(links)
    }
}
