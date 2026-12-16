package io.github.tanmayvaity.stash.feature.browser.presentation

import java.net.URI

/** What the browser's top bar shows about the page. */
data class BrowserUiState(
    val url: String,
    val title: String? = null,
    /** Loading progress, 0 to 100; 100 when the page has finished. */
    val progress: Int = 0,
    val canGoBack: Boolean = false,
) {
    val loading: Boolean get() = progress < 100

    /** The site's name without "www.", or the whole address if it has none. */
    val domain: String
        get() = runCatching { URI(url).host?.removePrefix("www.") }.getOrNull() ?: url

    /** The page title once known; the domain until then. */
    val heading: String get() = title?.takeIf { it.isNotBlank() && it != url } ?: domain
}
