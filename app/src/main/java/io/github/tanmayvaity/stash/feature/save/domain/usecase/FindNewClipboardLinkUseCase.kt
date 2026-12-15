package io.github.tanmayvaity.stash.feature.save.domain.usecase

import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import javax.inject.Inject

/** Returns the link in copied [text] when it is a web link that is not saved yet. */
class FindNewClipboardLinkUseCase @Inject constructor(
    private val parseLink: ParseLinkUseCase,
    private val repository: SaveRepository,
) {
    suspend operator fun invoke(text: String?): String? {
        val link = text?.let { parseLink(it) } ?: return null
        return link.url.takeIf { repository.findByUrl(it) == null }
    }
}
