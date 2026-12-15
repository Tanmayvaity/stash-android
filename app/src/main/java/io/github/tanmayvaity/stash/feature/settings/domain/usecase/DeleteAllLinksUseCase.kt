package io.github.tanmayvaity.stash.feature.settings.domain.usecase

import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import javax.inject.Inject

/** Removes every saved link. Categories and site rules stay. */
class DeleteAllLinksUseCase @Inject constructor(private val links: LinkRepository) {
    suspend operator fun invoke() = links.deleteAllLinks()
}
