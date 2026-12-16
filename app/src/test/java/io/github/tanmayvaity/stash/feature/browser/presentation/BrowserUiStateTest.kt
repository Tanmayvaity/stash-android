package io.github.tanmayvaity.stash.feature.browser.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserUiStateTest {
    @Test
    fun `heading is the domain until the title arrives`() {
        val state = BrowserUiState("https://www.theverge.com/tech/1")
        assertEquals("theverge.com", state.domain)
        assertEquals("theverge.com", state.heading)
        assertEquals("The Verge", state.copy(title = "The Verge").heading)
        assertEquals("theverge.com", state.copy(title = "  ").heading)
    }

    @Test
    fun `an address without a host is shown as is`() {
        assertEquals("not a url", BrowserUiState("not a url").domain)
    }

    @Test
    fun `loading until progress reaches 100`() {
        assertTrue(BrowserUiState("https://a.com", progress = 40).loading)
        assertFalse(BrowserUiState("https://a.com", progress = 100).loading)
    }
}
