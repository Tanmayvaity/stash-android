package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import javax.inject.Inject

class DeleteLinkUseCase @Inject constructor(private val repository: LinkRepository) {
    suspend operator fun invoke(id: Long) = repository.deleteLink(id)
}
