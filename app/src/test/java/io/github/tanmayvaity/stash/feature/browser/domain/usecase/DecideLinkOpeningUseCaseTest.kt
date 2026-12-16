package io.github.tanmayvaity.stash.feature.browser.domain.usecase

import io.github.tanmayvaity.stash.feature.browser.domain.model.LinkOpening
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.testing.FakeInAppBrowserSupport
import org.junit.Assert.assertEquals
import org.junit.Test

class DecideLinkOpeningUseCaseTest {
    private val support = FakeInAppBrowserSupport()
    private val decide = DecideLinkOpeningUseCase(support)

    @Test
    fun `default app setting always opens outside`() {
        assertEquals(LinkOpening.External("https://example.com"), decide("https://example.com", OpenLinksIn.DefaultApp))
    }

    @Test
    fun `in-app setting keeps web links inside Stash`() {
        assertEquals(LinkOpening.InApp("https://example.com/a"), decide("https://example.com/a", OpenLinksIn.InAppBrowser))
        assertEquals(LinkOpening.InApp("HTTP://example.com"), decide("HTTP://example.com", OpenLinksIn.InAppBrowser))
    }

    @Test
    fun `links that are not web pages go to their app`() {
        listOf("mailto:a@b.c", "tel:123", "intent://scan#Intent;end", "ftp://example.com", "example.com").forEach { url ->
            assertEquals(url, LinkOpening.External(url), decide(url, OpenLinksIn.InAppBrowser))
        }
    }

    @Test
    fun `counts as default app while the WebView lacks support`() {
        support.isSupported = false
        assertEquals(LinkOpening.External("https://example.com"), decide("https://example.com", OpenLinksIn.InAppBrowser))
        assertEquals(OpenLinksIn.DefaultApp, decide.effective(OpenLinksIn.InAppBrowser))

        support.isSupported = true
        assertEquals(OpenLinksIn.InAppBrowser, decide.effective(OpenLinksIn.InAppBrowser))
    }
}
