package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.feature.save.domain.model.ParsedLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.ParseLinkUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ParseLinkUseCaseTest {
    private val parse = ParseLinkUseCase()

    @Test
    fun `keeps a clean url and drops www from the domain`() {
        assertEquals(
            ParsedLink("https://www.example.com/a/b?id=3#top", "example.com"),
            parse("https://www.Example.com/a/b?id=3#top"),
        )
    }

    @Test
    fun `adds https to bare domains`() {
        assertEquals(ParsedLink("https://blog.example.dev/kv-store", "blog.example.dev"), parse(" blog.example.dev/kv-store "))
    }

    @Test
    fun `finds the link inside shared text and trims punctuation`() {
        assertEquals(
            "https://youtube.com/watch?v=abc",
            parse("Watch this: https://youtube.com/watch?v=abc!")?.url,
        )
    }

    @Test
    fun `removes tracking parameters when asked`() {
        val input = "https://site.com/p?utm_source=x&id=7&fbclid=y&UTM_Campaign=z&si=q"
        assertEquals("https://site.com/p?id=7", parse(input)?.url)
        assertEquals(input, parse(input, removeTracking = false)?.url)
        assertEquals("https://site.com/p", parse("https://site.com/p?utm_source=x")?.url)
    }

    @Test
    fun `rejects input without a usable web address`() {
        assertNull(parse(""))
        assertNull(parse("just some words"))
        assertNull(parse("localhost"))
        assertNull(parse("ftp://files.example.com/x"))
        assertNull(parse("mailto:me@example.com"))
    }
}
