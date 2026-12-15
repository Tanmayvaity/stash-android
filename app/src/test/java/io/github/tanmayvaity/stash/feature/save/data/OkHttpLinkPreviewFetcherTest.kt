package io.github.tanmayvaity.stash.feature.save.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class OkHttpLinkPreviewFetcherTest {
    private val server = MockWebServer()
    private val fetcher = OkHttpLinkPreviewFetcher(OkHttpClient(), Dispatchers.IO)

    @Before fun start() = server.start()

    @After fun stop() = server.close()

    @Test
    fun `reads the preview from an html page`() = runTest {
        server.enqueue(
            MockResponse.Builder()
                .setHeader("Content-Type", "text/html; charset=utf-8")
                .body("<html><head><meta property=\"og:title\" content=\"Hello\"></head></html>")
                .build(),
        )
        assertEquals("Hello", fetcher.fetch(server.url("/page").toString())?.title)
    }

    @Test
    fun `returns null for errors and non html`() = runTest {
        server.enqueue(MockResponse.Builder().code(404).build())
        assertNull(fetcher.fetch(server.url("/missing").toString()))

        server.enqueue(MockResponse.Builder().setHeader("Content-Type", "application/pdf").body("%PDF").build())
        assertNull(fetcher.fetch(server.url("/file.pdf").toString()))
    }
}
