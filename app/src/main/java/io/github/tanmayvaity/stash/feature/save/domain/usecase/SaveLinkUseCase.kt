package io.github.tanmayvaity.stash.feature.save.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Link
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import javax.inject.Inject

sealed interface SaveResult {
    data class Saved(val id: Long) : SaveResult

    /** The URL is already saved; nothing was written. */
    data class Duplicate(val existing: Link) : SaveResult
}

/** Saves a link unless the same URL is already in Stash. */
class SaveLinkUseCase @Inject constructor(private val repository: SaveRepository) {
    suspend operator fun invoke(link: NewLink): SaveResult {
        repository.findByUrl(link.url)?.let { return SaveResult.Duplicate(it) }
        val title = link.title.trim().ifEmpty { link.domain }
        return SaveResult.Saved(repository.save(link.copy(title = title, tags = link.tags.distinct())))
    }
}
