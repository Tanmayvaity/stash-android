package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview

interface LinkPreviewFetcher {
    /** Downloads the page at [url] and reads its title and description; null when that fails. */
    suspend fun fetch(url: String): LinkPreview?
}
