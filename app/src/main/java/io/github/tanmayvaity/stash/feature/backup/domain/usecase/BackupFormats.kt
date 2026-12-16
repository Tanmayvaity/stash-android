package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.time.Instant

/** Stash's own JSON backup format. */
@Serializable
internal data class StashBackup(val app: String = "Stash", val version: Int = 1, val exportedAt: String, val links: List<Item>) {
    @Serializable
    data class Item(
        val url: String,
        val title: String,
        val description: String? = null,
        val category: String? = null,
        val tags: List<String> = emptyList(),
        val savedAt: String? = null,
        val autoSorted: Boolean = false,
    )
}

internal object BackupFormats {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    fun toJson(links: List<PortableLink>, now: Instant): String = json.encodeToString(
        StashBackup.serializer(),
        StashBackup(
            exportedAt = now.toString(),
            links = links.map {
                StashBackup.Item(it.url, it.title, it.description, it.category, it.tags, it.savedAt?.toString(), it.autoSorted)
            },
        ),
    )

    fun fromJson(text: String): List<PortableLink> = json.decodeFromString(StashBackup.serializer(), text).links.map {
        PortableLink(it.url, it.title, it.description, it.category, it.tags, it.savedAt?.let(::parseInstant), it.autoSorted)
    }

    // CSV (RFC 4180)

    private val CSV_HEADER = listOf("url", "title", "description", "category", "tags", "saved_at")

    fun toCsv(links: List<PortableLink>): String = buildString {
        appendLine(CSV_HEADER.joinToString(","))
        links.forEach { l ->
            appendLine(
                listOf(l.url, l.title, l.description.orEmpty(), l.category.orEmpty(), l.tags.joinToString(" "), l.savedAt?.toString().orEmpty())
                    .joinToString(",") { it.csvEscape() },
            )
        }
    }

    fun fromCsv(text: String): List<PortableLink> {
        val rows = parseCsv(text).filter { row -> row.any { it.isNotBlank() } }
        if (rows.isEmpty()) return emptyList()
        val header = rows.first().map { it.trim().lowercase() }
        val urlHeader = URL_HEADERS.firstOrNull { it in header }
        val hasHeader = urlHeader != null
        val index = { name: String, fallback: Int -> if (hasHeader) header.indexOf(name) else fallback }
        val urlAt = index(urlHeader ?: "url", 0)
        val titleAt = index("title", 1)
        val descriptionAt = index("description", -1)
        val categoryAt = index("category", -1)
        val tagsAt = index("tags", -1)
        val savedAt = index("saved_at", -1)
        return rows.drop(if (hasHeader) 1 else 0).mapNotNull { row ->
            fun col(i: Int) = row.getOrNull(i)?.trim()?.ifEmpty { null }
            val url = col(urlAt) ?: return@mapNotNull null
            PortableLink(
                url = url,
                title = col(titleAt) ?: url,
                description = col(descriptionAt),
                category = col(categoryAt),
                tags = col(tagsAt)?.split(Regex("[\\s,]+"))?.filter { it.isNotBlank() }.orEmpty(),
                savedAt = col(savedAt)?.let(::parseInstant),
            )
        }
    }

    /** Column names that hold the link, in order of preference. */
    private val URL_HEADERS = listOf("url", "link", "href", "address")

    private fun String.csvEscape(): String =
        if (any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"${replace("\"", "\"\"")}\"" else this

    private fun parseCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                quoted && c == '"' && text.getOrNull(i + 1) == '"' -> { field.append('"'); i++ }
                c == '"' -> quoted = !quoted
                !quoted && c == ',' -> { row.add(field.toString()); field.clear() }
                !quoted && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && text.getOrNull(i + 1) == '\n') i++
                    row.add(field.toString()); field.clear()
                    rows.add(row); row = mutableListOf()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) { row.add(field.toString()); rows.add(row) }
        return rows
    }

    // Netscape bookmark file: what Chrome, Firefox, Safari and Edge export and import.

    fun toBookmarksHtml(links: List<PortableLink>): String = buildString {
        appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
        appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
        appendLine("<TITLE>Bookmarks</TITLE>")
        appendLine("<H1>Stash</H1>")
        appendLine("<DL><p>")
        links.groupBy { it.category }.forEach { (category, items) ->
            val indent = if (category != null) "        " else "    "
            if (category != null) {
                appendLine("    <DT><H3>${category.html()}</H3>")
                appendLine("    <DL><p>")
            }
            items.forEach { l ->
                append(indent).append("<DT><A HREF=\"${l.url.html()}\"")
                l.savedAt?.let { append(" ADD_DATE=\"${it.epochSecond}\"") }
                if (l.tags.isNotEmpty()) append(" TAGS=\"${l.tags.joinToString(",").html()}\"")
                appendLine(">${l.title.html()}</A>")
                l.description?.let { appendLine("$indent<DD>${it.html()}") }
            }
            if (category != null) appendLine("    </DL><p>")
        }
        appendLine("</DL><p>")
    }

    /** Reads every bookmark; its nearest folder name becomes the category. */
    fun fromBookmarksHtml(text: String): List<PortableLink> {
        val doc = Jsoup.parse(text)
        return doc.select("a[href]").mapNotNull { a ->
            val url = a.attr("href").trim()
            if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) return@mapNotNull null
            PortableLink(
                url = url,
                title = a.text().trim().ifEmpty { url },
                category = a.folderName(),
                tags = a.attr("tags").split(',').map { it.trim() }.filter { it.isNotEmpty() },
                savedAt = a.attr("add_date").toLongOrNull()?.let { Instant.ofEpochSecond(it) },
            )
        }
    }

    private fun Element.folderName(): String? {
        // Browsers nest <DT><H3>Folder</H3><DL>…links…</DL>. Walk up to the enclosing DL and
        // look for the H3 just before it.
        var node: Element? = parent()
        while (node != null) {
            if (node.tagName() == "dl") {
                val header = node.previousElementSibling()?.takeIf { it.tagName() == "h3" }
                    ?: node.parent()?.takeIf { it.tagName() == "dt" }?.selectFirst("> h3")
                if (header != null) return header.text().trim().ifEmpty { null }
            }
            node = node.parent()
        }
        return null
    }

    // Markdown: a "## Category" heading per category with "- [title](url)" bullets under it.

    private const val UNSORTED_HEADING = "Unsorted"

    fun toMarkdown(links: List<PortableLink>): String = buildString {
        appendLine("# Stash links")
        // Categories first in the order they appear, Unsorted last.
        val groups = links.groupBy { it.category }.entries.sortedBy { it.key == null }
        groups.forEach { (category, items) ->
            appendLine()
            appendLine("## ${category ?: UNSORTED_HEADING}")
            appendLine()
            items.forEach { l ->
                append("- [").append(l.title.markdownEscape()).append("](").append(l.url.markdownUrl()).append(")")
                l.description?.replace(Regex("\\s+"), " ")?.trim()?.takeIf { it.isNotEmpty() }?.let { append(" — ").append(it) }
                appendLine()
            }
        }
    }

    private val MARKDOWN_LINK = Regex("""\[((?:\\.|[^\]\\])*)]\(\s*<?([^)\s>]+)>?(?:\s+"[^"]*")?\s*\)""")
    private val MARKDOWN_IMAGE = Regex("""!\[(?:\\.|[^\]\\])*]\(\s*<?[^)\s>]+>?(?:\s+"[^"]*")?\s*\)""")
    private val BARE_URL = Regex("""https?://[^\s<>()\[\]]+""", RegexOption.IGNORE_CASE)
    private val HEADING = Regex("""^(#{1,6})\s+(.*?)\s*#*\s*$""")

    /**
     * Reads "[title](url)" links and bare URLs from any Markdown file. A heading of level 2 or
     * deeper puts the links under it into the category of that name ("Unsorted" means none);
     * the top-level "#" heading is the document's title. Text after a link on the same line
     * becomes its description.
     */
    fun fromMarkdown(text: String): List<PortableLink> {
        var category: String? = null
        val links = mutableListOf<PortableLink>()
        text.lineSequence().forEach { raw ->
            HEADING.find(raw.trim())?.let { m ->
                if (m.groupValues[1].length >= 2) {
                    category = m.groupValues[2].trim().takeUnless { it.isEmpty() || it.equals(UNSORTED_HEADING, true) }
                }
                return@forEach
            }
            // ![alt](src) is an embedded image, not a saved link; drop it before looking for links.
            val line = MARKDOWN_IMAGE.replace(raw.trim(), " ").trim()
            val matches = MARKDOWN_LINK.findAll(line).toList()
            if (matches.isNotEmpty()) {
                // Bare or <angle-bracket> URLs next to the [title](url) links count too.
                val outside = MARKDOWN_LINK.replace(line, " ")
                val rest = line.substring(matches.last().range.last + 1)
                    .trim().trimStart('—', '–', '-', ':', ' ').trim()
                matches.forEach { m ->
                    val url = m.groupValues[2].trim()
                    val title = m.groupValues[1].replace(Regex("""\\(.)"""), "$1").trim()
                    links += PortableLink(
                        url = url,
                        title = title.ifEmpty { url },
                        description = rest.takeIf { matches.size == 1 && it.isNotEmpty() && !BARE_URL.containsMatchIn(it) },
                        category = category,
                    )
                }
                links += bareUrls(outside, category)
            } else {
                links += bareUrls(line, category)
            }
        }
        return links
    }

    private fun bareUrls(text: String, category: String?): List<PortableLink> =
        BARE_URL.findAll(text).map { m ->
            val url = m.value.trimEnd('.', ',', ';', ':', '!', '?')
            PortableLink(url = url, title = url, category = category)
        }.toList()

    /** True when the text reads as Markdown: headings, bullets of links, or "[title](url)" links. */
    fun looksLikeMarkdown(text: String): Boolean =
        text.lineSequence().any { line ->
            val t = line.trimStart()
            HEADING.containsMatchIn(t) || MARKDOWN_LINK.containsMatchIn(t)
        }

    private fun String.markdownEscape(): String = replace("\\", "\\\\").replace("[", "\\[").replace("]", "\\]")

    private fun String.markdownUrl(): String = replace(" ", "%20").replace("(", "%28").replace(")", "%29")

    private fun String.html(): String =
        replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun parseInstant(value: String): Instant? = runCatching { Instant.parse(value) }.getOrNull()
}
