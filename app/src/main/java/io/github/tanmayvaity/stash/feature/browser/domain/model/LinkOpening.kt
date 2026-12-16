package io.github.tanmayvaity.stash.feature.browser.domain.model

/** How a tapped link is opened. */
sealed interface LinkOpening {
    val url: String

    /** In Stash's own browser screen. */
    data class InApp(override val url: String) : LinkOpening

    /** In the phone's app for it (usually the browser). */
    data class External(override val url: String) : LinkOpening
}
