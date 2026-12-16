package io.github.tanmayvaity.stash.feature.browser.domain.usecase

import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
import io.github.tanmayvaity.stash.feature.browser.domain.model.LinkOpening
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import javax.inject.Inject

/**
 * Decides where a tapped link opens. Only web (http/https) links can go to the in-app browser;
 * anything else goes to the default app.
 *
 * While this phone's WebView can't show pages in-app the setting is hidden and counts as Default
 * app, whatever was stored. The stored choice is kept, so it applies once a WebView update adds
 * support.
 */
class DecideLinkOpeningUseCase @Inject constructor(private val support: InAppBrowserSupport) {
    operator fun invoke(url: String, preference: OpenLinksIn): LinkOpening =
        if (effective(preference) == OpenLinksIn.InAppBrowser && url.isWebAddress()) LinkOpening.InApp(url)
        else LinkOpening.External(url)

    /** The setting as it applies on this phone. */
    fun effective(preference: OpenLinksIn): OpenLinksIn =
        if (support.isSupported) preference else OpenLinksIn.DefaultApp

    private fun String.isWebAddress(): Boolean {
        val scheme = substringBefore("://", missingDelimiterValue = "").lowercase()
        return scheme == "http" || scheme == "https"
    }
}
