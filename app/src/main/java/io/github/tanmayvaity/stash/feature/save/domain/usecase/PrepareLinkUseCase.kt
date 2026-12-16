package io.github.tanmayvaity.stash.feature.save.domain.usecase

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.ParsedLink
import io.github.tanmayvaity.stash.core.domain.model.Link
import javax.inject.Inject

/** Options that come from Settings. */
data class SaveOptions(
    val autoSort: Boolean = true,
    val fetchPreviews: Boolean = true,
    val removeTracking: Boolean = true,
    val warnDuplicates: Boolean = true,
)

/** Everything the Save screens show about a link before it is saved. */
data class PreparedLink(
    val link: ParsedLink,
    val preview: LinkPreview?,
    val suggestion: CategorySuggestion?,
    val tags: List<String>,
    /** Set when this URL is already saved and duplicate warnings are on. */
    val existing: Link?,
)

/** Parses input, fetches the page preview, suggests a category and tags, and checks for duplicates. */
class PrepareLinkUseCase @Inject constructor(
    private val parseLink: ParseLinkUseCase,
    private val previewFetcher: LinkPreviewFetcher,
    private val classifier: LinkClassifier,
    private val suggestTags: SuggestTagsUseCase,
    private val repository: SaveRepository,
) {
    /** Returns null when [input] holds no usable web address. */
    suspend operator fun invoke(input: String, categories: List<Category>, options: SaveOptions): PreparedLink? {
        val link = parseLink(input, options.removeTracking) ?: return null
        val existing = if (options.warnDuplicates) repository.findByUrl(link.url) else null
        val preview = if (options.fetchPreviews) previewFetcher.fetch(link.url) else null
        val suggestion = if (options.autoSort) {
            classifier.classify(
                LinkToClassify(link.url, link.domain, preview?.title, preview?.description, preview?.keywords.orEmpty()),
                categories,
            )
        } else {
            null
        }
        val tags = suggestTags(preview?.title, preview?.keywords.orEmpty())
        return PreparedLink(link, preview, suggestion, tags, existing)
    }
}
