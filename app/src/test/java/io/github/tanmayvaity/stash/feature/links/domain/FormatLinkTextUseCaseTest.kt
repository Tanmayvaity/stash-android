package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FormatLinkTextUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatLinkTextUseCaseTest {
    private val format = FormatLinkTextUseCase()
    private val title = "Attention Is All You Need"
    private val url = "https://arxiv.org/abs/1706.03762"

    @Test
    fun formats() {
        assertEquals(url, format(title, url, CopyFormat.Url))
        assertEquals("[$title]($url)", format(title, url, CopyFormat.Markdown))
        assertEquals("$title — $url", format(title, url, CopyFormat.TitleAndUrl))
    }

    @Test
    fun `adds the category line when asked`() {
        assertEquals("$url\nSaved in AI", format(title, url, CopyFormat.Url, "AI", includeCategory = true))
        assertEquals(url, format(title, url, CopyFormat.Url, null, includeCategory = true))
    }

    @Test
    fun `escapes brackets in markdown titles and falls back to the url`() {
        assertEquals("[a \\[b\\]]($url)", format("a [b]", url, CopyFormat.Markdown))
        assertEquals(url, format("  ", url, CopyFormat.TitleAndUrl))
    }
}
