package io.github.tanmayvaity.stash.feature.save.data

import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import org.jsoup.Jsoup
import kotlin.math.ceil

/** Reads Open Graph / Twitter / standard meta tags and estimates reading time from body text. */
internal object HtmlPreviewParser {
    private const val WORDS_PER_MINUTE = 230
    private const val MIN_WORDS_FOR_ESTIMATE = 300

    fun parse(html: String, baseUrl: String): LinkPreview {
        val doc = Jsoup.parse(html, baseUrl)
        fun meta(vararg keys: String): String? = keys.firstNotNullOfOrNull { key ->
            doc.selectFirst("meta[property=$key], meta[name=$key]")?.attr("content")?.clean()
        }

        val title = meta("og:title", "twitter:title") ?: doc.title().clean()
        val description = meta("og:description", "twitter:description", "description")
        val siteName = meta("og:site_name", "application-name")
        val keywords = (
            meta("keywords")?.split(',').orEmpty() +
                doc.select("meta[property=article:tag]").map { it.attr("content") }
            )
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()

        val body = (doc.selectFirst("article") ?: doc.body())?.text().orEmpty()
        val words = body.split(Regex("\\s+")).count { it.isNotBlank() }
        val minutes = if (words >= MIN_WORDS_FOR_ESTIMATE) ceil(words / WORDS_PER_MINUTE.toDouble()).toInt() else null

        val image = (
            listOfNotNull(meta("og:image:secure_url", "og:image", "og:image:url", "twitter:image", "twitter:image:src")) +
                doc.select("link[rel~=(?i)apple-touch-icon], link[rel~=(?i)^icon$], link[rel~=(?i)shortcut icon]")
                    .map { it.attr("href") }
            )
            .firstNotNullOfOrNull { it.absoluteHttpUrl(baseUrl) }

        return LinkPreview(title, description, siteName, minutes, keywords, image)
    }

    private fun String.clean(): String? = replace(Regex("\\s+"), " ").trim().ifEmpty { null }

    /** This address made absolute against [base]; null unless it ends up http or https. */
    private fun String.absoluteHttpUrl(base: String): String? = runCatching {
        val resolved = java.net.URI(base).resolve(trim().replace(" ", "%20"))
        resolved.toString().takeIf { resolved.scheme in setOf("http", "https") && !resolved.host.isNullOrEmpty() }
    }.getOrNull()
}
