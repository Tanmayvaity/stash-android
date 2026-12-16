package io.github.tanmayvaity.stash.feature.browser.data

import androidx.web.WebFeature
import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
import javax.inject.Inject
import javax.inject.Singleton

/** Asks the installed WebView whether it offers the Compose web surface (androidx.web). */
@Singleton
class WebFeatureInAppBrowserSupport @Inject constructor() : InAppBrowserSupport {
    override val isSupported: Boolean by lazy {
        runCatching {
            WebFeature.isFeatureSupported(WebFeature.WEB_CONTENT) && WebFeature.isFeatureSupported(WebFeature.WEB_SURFACE)
        }.getOrDefault(false)
    }
}
