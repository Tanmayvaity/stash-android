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
            imageUrl = "https://arxiv.org/static/og.png",
        ),
        PortableLink(url = "https://example.com/", title = "Example & <friends>", savedAt = saved),
    )

    @Test
    fun jsonRoundTripKeepsEverything() {
        val text = BackupFormats.toJson(links, saved)
        assertEquals(links, BackupFormats.fromJson(text))
    }

    @Test
    fun jsonFromBeforePicturesStillImports() {
        val text = """{"app":"Stash","version":1,"exportedAt":"2026-12-10T08:30:00Z","links":[{"url":"https://a.dev/","title":"A"}]}"""
        assertEquals(null, BackupFormats.fromJson(text).single().imageUrl)
    }

    @Test
    fun csvRoundTripHandlesQuotesCommasAndNewlines() {
        val text = BackupFormats.toCsv(links)
        // CSV is for spreadsheets, so it leaves out the auto-sorted marker and the picture.
        assertEquals(links.map { it.copy(autoSorted = false, imageUrl = null) }, BackupFormats.fromCsv(text))
    }

    @Test
    fun csvWithOnlyAUrlColumnIsAccepted() {
        val parsed = BackupFormats.fromCsv("url\nhttps://a.dev/x\nhttps://b.dev/y\n")
        assertEquals(listOf("https://a.dev/x", "https://b.dev/y"), parsed.map { it.url })
    }

    @Test
    fun csvFolderOrCollectionColumnBecomesTheCategory() {
        listOf("Folder", "collection", "group", "LIST", "Categories").forEach { header ->
            val parsed = BackupFormats.fromCsv("title,url,$header\nAllocator,https://a.dev/x,Dev\nNo folder,https://b.dev/y,\n")
            assertEquals(header, listOf("Dev", null), parsed.map { it.category })
            assertEquals(header, listOf("https://a.dev/x", "https://b.dev/y"), parsed.map { it.url })
        }
    }

    @Test
    fun csvTagOrLabelColumnBecomesTags() {
        listOf("tag", "Labels", "label").forEach { header ->
            val parsed = BackupFormats.fromCsv("url,title,$header\nhttps://a.dev/x,Allocator,rust memory\n")
            assertEquals(header, listOf("rust", "memory"), parsed.single().tags)
            assertEquals(header, "Allocator", parsed.single().title)
        }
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

    @Test
    fun markdownRoundTripKeepsTitlesUrlsCategoriesAndDescriptions() {
        val text = BackupFormats.toMarkdown(links)
        assertEquals(
            listOf(
                PortableLink("https://arxiv.org/abs/1706.03762", "Attention, \"is\" all you need", "Line one line two", "AI"),
                PortableLink("https://example.com/", "Example & <friends>"),
            ),
            BackupFormats.fromMarkdown(text),
        )
    }

    @Test
    fun markdownExportGroupsByCategoryWithUnsortedLast() {
        val text = BackupFormats.toMarkdown(
            listOf(
                PortableLink("https://u.dev", "Loose"),
                PortableLink("https://d.dev", "Tool [beta]", category = "Dev"),
            ),
        )
        assertEquals(
            "# Stash links\n\n## Dev\n\n- [Tool \\[beta\\]](https://d.dev)\n\n## Unsorted\n\n- [Loose](https://u.dev)\n",
            text,
        )
    }

    @Test
    fun markdownReadsHandWrittenNotes() {
        val text = """
            # Reading list
            Some intro text with https://intro.dev/page.
            ## Design
            * [Refactoring UI](https://refactoringui.com) - great book
            1. <https://m3.material.io> and [two](https://two.dev)
            ### Later
            - https://later.dev/x
        """.trimIndent()
        val parsed = BackupFormats.fromMarkdown(text)
        assertEquals(
            listOf("https://intro.dev/page", "https://refactoringui.com", "https://two.dev", "https://m3.material.io", "https://later.dev/x"),
            parsed.map { it.url },
        )
        assertEquals(listOf(null, "Design", "Design", "Design", "Later"), parsed.map { it.category })
        assertEquals("great book", parsed[1].description)
        assertEquals("Refactoring UI", parsed[1].title)
    }

    @Test
    fun markdownSkipsEmbeddedImages() {
        val md = """
            ## Design
            - ![screenshot](https://site.com/shot.png)
            - [Material 3](https://m3.material.io) — the guidelines ![icon](https://m3.material.io/icon.svg)
            [![badge](https://img.shields.io/b.svg)](https://github.com/a/b)
            https://plain.dev
        """.trimIndent()
        val links = BackupFormats.fromMarkdown(md)
        assertEquals(
            listOf("https://m3.material.io", "https://github.com/a/b", "https://plain.dev"),
            links.map { it.url },
        )
        assertEquals("Design", links.first().category)
    }

    @Test
    fun csvPutsNamedLinkColumnsFirst() {
        listOf("link", "HREF", "Address").forEach { name ->
            val csv = "image,$name,title\nhttps://cdn.dev/pic.jpg,https://a.dev,A\n"
            val links = BackupFormats.fromCsv(csv)
            assertEquals(listOf("https://a.dev", "https://cdn.dev/pic.jpg"), links.map { it.url })
            assertEquals(listOf("A", "A"), links.map { it.title })
        }
    }

    @Test
    fun csvFindsTheLinkColumnInAHeaderlessFile() {
        val csv = "Article A,https://a.dev/post\nArticle B,https://b.dev/post\n"
        val links = BackupFormats.fromCsv(csv)
        assertEquals(listOf("https://a.dev/post", "https://b.dev/post"), links.map { it.url })
        assertEquals(listOf("Article A", "Article B"), links.map { it.title })
    }

    @Test
    fun csvKeepsEveryLinkInARowIncludingImages() {
        val csv = "picture,page,caption\n" +
            "https://cdn.dev/cat.jpg,https://a.dev,Cats\n" +
            "https://cdn.dev/dog.png?w=200,https://b.dev,Dogs\n"
        val links = BackupFormats.fromCsv(csv)
        assertEquals(
            listOf("https://cdn.dev/cat.jpg", "https://a.dev", "https://cdn.dev/dog.png?w=200", "https://b.dev"),
            links.map { it.url },
        )
        assertEquals(listOf("Cats", "Cats", "Dogs", "Dogs"), links.map { it.title })
    }

    @Test
    fun csvKeepsRowDetailsOnEveryLinkAndSkipsTextThatOnlyMentionsALink() {
        val csv = "url,mirror,title,description,category\n" +
            "https://a.dev,https://mirror.a.dev,A,see https://a.dev for more,Dev\n"
        val links = BackupFormats.fromCsv(csv)
        assertEquals(listOf("https://a.dev", "https://mirror.a.dev"), links.map { it.url })
        links.forEach {
            assertEquals("A", it.title)
            assertEquals("see https://a.dev for more", it.description)
            assertEquals("Dev", it.category)
        }
    }

    @Test
    fun csvReadsAWebsiteColumn() {
        val csv = "name,website,notes\nStash,https://stash.dev,a link saver\n"
        val link = BackupFormats.fromCsv(csv).single()
        assertEquals("https://stash.dev", link.url)
        assertEquals("Stash", link.title)
    }

    @Test
    fun csvOfOnlyImagesImportsThemAll() {
        val csv = "https://cdn.dev/a.png,https://cdn.dev/a-large.png\nhttps://cdn.dev/b.png,https://cdn.dev/b-large.png\n"
        assertEquals(
            listOf("https://cdn.dev/a.png", "https://cdn.dev/a-large.png", "https://cdn.dev/b.png", "https://cdn.dev/b-large.png"),
            BackupFormats.fromCsv(csv).map { it.url },
        )
    }
}
