package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.BackupFormats
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class BackupFormatsTest {
    private val saved = Instant.parse("2026-12-10T08:30:00Z")
    private val links = listOf(
        PortableLink(
            url = "https://arxiv.org/abs/1706.03762",
            title = "Attention, \"is\" all you need",
            description = "Line one\nline two",
            category = "AI",
            tags = listOf("transformers", "paper"),
            savedAt = saved,
            autoSorted = true,
        ),
        PortableLink(url = "https://example.com/", title = "Example & <friends>", savedAt = saved),
    )

    @Test
    fun jsonRoundTripKeepsEverything() {
        val text = BackupFormats.toJson(links, saved)
        assertEquals(links, BackupFormats.fromJson(text))
    }

    @Test
    fun csvRoundTripHandlesQuotesCommasAndNewlines() {
        val text = BackupFormats.toCsv(links)
        // CSV is for spreadsheets, so it leaves out the auto-sorted marker.
        assertEquals(links.map { it.copy(autoSorted = false) }, BackupFormats.fromCsv(text))
    }

    @Test
    fun csvWithOnlyAUrlColumnIsAccepted() {
        val parsed = BackupFormats.fromCsv("url\nhttps://a.dev/x\nhttps://b.dev/y\n")
        assertEquals(listOf("https://a.dev/x", "https://b.dev/y"), parsed.map { it.url })
    }

    @Test
    fun bookmarksRoundTripKeepsFolderTagsAndDate() {
        val parsed = BackupFormats.fromBookmarksHtml(BackupFormats.toBookmarksHtml(links))
        assertEquals(links.map { it.url }, parsed.map { it.url })
        assertEquals(links.map { it.title }, parsed.map { it.title })
        assertEquals("AI", parsed[0].category)
        assertEquals(listOf("transformers", "paper"), parsed[0].tags)
        assertEquals(saved, parsed[0].savedAt)
    }

    @Test
    fun browserBookmarksUseTheNearestFolder() {
        val html = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <DL><p>
              <DT><H3>Bookmarks bar</H3>
              <DL><p>
                <DT><A HREF="https://top.example/" ADD_DATE="1765355400">Top</A>
                <DT><H3>Design</H3>
                <DL><p>
                  <DT><A HREF="https://figma.com/file">Figma file</A>
                </DL><p>
              </DL><p>
            </DL><p>
        """.trimIndent()
        val parsed = BackupFormats.fromBookmarksHtml(html)
        assertEquals(listOf("Bookmarks bar", "Design"), parsed.map { it.category })
        assertEquals(Instant.ofEpochSecond(1765355400), parsed[0].savedAt)
    }
}
