package io.github.tanmayvaity.stash.feature.browser.domain

/** Whether this phone's WebView can show pages inside Stash. */
interface InAppBrowserSupport {
    val isSupported: Boolean
}
