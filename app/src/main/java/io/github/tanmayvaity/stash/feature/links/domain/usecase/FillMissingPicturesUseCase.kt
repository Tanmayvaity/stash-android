package io.github.tanmayvaity.stash.feature.links.domain.usecase

import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

/**
 * Looks up the page picture for links saved before pictures were kept (or saved with previews
 * off), a few pages at a time, until every link has been checked once. Returns how many it checked.
 */
class FillMissingPicturesUseCase @Inject constructor(
    private val links: LinkRepository,
    private val previews: LinkPreviewFetcher,
) {
    suspend operator fun invoke(batchSize: Int = BATCH_SIZE): Int = coroutineScope {
        var checked = 0
        while (true) {
            val batch = links.linksNeedingPicture(batchSize)
            if (batch.isEmpty()) break
            batch.map { link ->
                async { links.setPicture(link.id, previews.fetch(link.url)?.imageUrl) }
            }.awaitAll()
            checked += batch.size
        }
        checked
    }

    private companion object {
        const val BATCH_SIZE = 3
    }
}
