package io.github.tanmayvaity.stash.feature.browser.domain.usecase

import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
import io.github.tanmayvaity.stash.feature.browser.domain.model.LinkOpening
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import javax.inject.Inject

/**
 * Decides where a tapped link opens. Only web (http/https) links can go to the in-app browser;
 * anything else, or any link when the WebView can't show pages in-app, goes to the default app.
 */
class DecideLinkOpeningUseCase @Inject constructor(private val support: InAppBrowserSupport) {
    operator fun invoke(url: String, preference: OpenLinksIn): LinkOpening {
        if (preference != OpenLinksIn.InAppBrowser || !url.isWebAddress()) return LinkOpening.External(url)
        return if (support.isSupported) LinkOpening.InApp(url) else LinkOpening.External(url, inAppUnsupported = true)
    }

    private fun String.isWebAddress(): Boolean {
        val scheme = substringBefore("://", missingDelimiterValue = "").lowercase()
        return scheme == "http" || scheme == "https"
    }
}
