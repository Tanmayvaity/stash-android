package io.github.tanmayvaity.stash.feature.save.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HtmlPreviewParserTest {
    @Test
    fun `prefers open graph tags`() {
        val html = """
            <html><head>
              <title>Fallback</title>
              <meta property="og:title" content="Build a key-value store in Rust, part 1">
              <meta property="og:description" content="An append-only log with checksums.">
              <meta property="og:site_name" content="Example Blog">
              <meta name="keywords" content="Rust, Databases ,">
              <meta property="article:tag" content="systems">
            </head><body><p>short</p></body></html>
        """.trimIndent()

        val preview = HtmlPreviewParser.parse(html, "https://blog.example.dev/")

        assertEquals("Build a key-value store in Rust, part 1", preview.title)
        assertEquals("An append-only log with checksums.", preview.description)
        assertEquals("Example Blog", preview.siteName)
        assertEquals(listOf("rust", "databases", "systems"), preview.keywords)
        assertNull(preview.readingMinutes)
    }

    @Test
    fun `falls back to title and meta description and estimates reading time`() {
        val words = List(2300) { "word" }.joinToString(" ")
        val html = "<html><head><title>  Plain   page </title><meta name=\"description\" content=\"Desc\"></head>" +
            "<body><article>$words</article></body></html>"

        val preview = HtmlPreviewParser.parse(html, "https://example.com/")

        assertEquals("Plain page", preview.title)
        assertEquals("Desc", preview.description)
        assertEquals(10, preview.readingMinutes)
    }
}
