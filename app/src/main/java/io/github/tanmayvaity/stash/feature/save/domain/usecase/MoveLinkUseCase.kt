package io.github.tanmayvaity.stash.feature.save.domain.usecase

import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import javax.inject.Inject

/** Moves a saved link to another category (null = Unsorted); the link is no longer auto-sorted. */
class MoveLinkUseCase @Inject constructor(private val repository: SaveRepository) {
    suspend operator fun invoke(linkId: Long, categoryId: Long?) = repository.moveToCategory(linkId, categoryId)
}
