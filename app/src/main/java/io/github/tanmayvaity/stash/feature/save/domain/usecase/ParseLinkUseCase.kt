package io.github.tanmayvaity.stash.feature.save.domain.usecase

import io.github.tanmayvaity.stash.feature.save.domain.model.ParsedLink
import java.net.URI
import java.net.URISyntaxException
import javax.inject.Inject

/**
 * Turns user input or text shared from another app into a clean link.
 *
 * - Finds the first web address in the text ("Look at this https://…" works).
 * - Adds `https://` when there is no scheme, and lower-cases the host.
 * - Optionally strips tracking parameters such as `utm_source` or `fbclid`.
 * Returns null when there is no usable web address.
 */
class ParseLinkUseCase @Inject constructor() {
    operator fun invoke(input: String, removeTracking: Boolean = true): ParsedLink? {
        val candidate = extractCandidate(input) ?: return null
        val withScheme = if (SCHEME.containsMatchIn(candidate)) candidate else "https://$candidate"
        val uri = try {
            URI(withScheme)
        } catch (_: URISyntaxException) {
            return null
        }
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()?.trimEnd('.')
        if (scheme !in setOf("http", "https") || host.isNullOrEmpty() || '.' !in host) return null

        val query = uri.rawQuery
            ?.split('&')
            ?.filter { it.isNotEmpty() && !(removeTracking && isTracking(it.substringBefore('='))) }
            ?.joinToString("&")
            ?.ifEmpty { null }
        val url = buildString {
            append(scheme).append("://")
            uri.rawUserInfo?.let { append(it).append('@') }
            append(host)
            if (uri.port != -1) append(':').append(uri.port)
            append(uri.rawPath.orEmpty())
            query?.let { append('?').append(it) }
            uri.rawFragment?.let { append('#').append(it) }
        }
        return ParsedLink(url = url, domain = host.removePrefix("www."))
    }

    private fun extractCandidate(input: String): String? {
        val text = input.trim()
        if (text.isEmpty()) return null
        URL_IN_TEXT.find(text)?.let { return it.value.trimEnd(*TRAILING_PUNCTUATION) }
        // No scheme: accept a single bare token that looks like a domain, e.g. "example.com/page".
        val token = text.split(Regex("\\s+")).singleOrNull() ?: return null
        return token.takeIf { BARE_DOMAIN.matches(it) }?.trimEnd(*TRAILING_PUNCTUATION)
    }

    private fun isTracking(name: String): Boolean {
        val key = name.lowercase()
        return key.startsWith("utm_") || key in TRACKING_KEYS
    }

    private companion object {
        val SCHEME = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
        val URL_IN_TEXT = Regex("https?://[^\\s<>\"]+", RegexOption.IGNORE_CASE)
        val BARE_DOMAIN = Regex("^(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(?::\\d+)?(?:[/?#]\\S*)?$")
        val TRAILING_PUNCTUATION = charArrayOf('.', ',', ')', ']', '!', '?', ';', ':', '\'', '"')
        val TRACKING_KEYS = setOf(
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid", "twclid",
            "igshid", "igsh", "mc_cid", "mc_eid", "_hsenc", "_hsmi", "mkt_tok", "ref_src", "ref_url",
            "si", "spm", "vero_id", "oly_enc_id", "oly_anon_id", "rb_clickid", "s_cid",
        )
    }
}
