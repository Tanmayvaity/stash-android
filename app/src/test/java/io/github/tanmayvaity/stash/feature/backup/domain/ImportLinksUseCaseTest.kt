package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSummary
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportedLinks
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.BackupFormats
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportResult
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.MAX_IMPORT_BYTES
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.time.Instant

class ImportLinksUseCaseTest {
    private class FakeBackup : BackupRepository {
        var received: List<PortableLink> = emptyList()
        var createCategories: Boolean? = null
        override suspend fun exportLinks() = emptyList<PortableLink>()
        override suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean): ImportedLinks {
            received = links
            this.createCategories = createCategories
            return ImportedLinks(links.size, 0, 0)
        }
        override suspend fun sortImportedLink(linkId: Long, categoryId: Long, autoSorted: Boolean) = true
    }

    private class FakeDocuments(private val text: String?) : DocumentStore {
        var maxBytes: Long? = null
        override suspend fun write(uri: String, text: String) = Unit
        override suspend fun read(uri: String, maxBytes: Long): String {
            this.maxBytes = maxBytes
            val t = text ?: throw IOException("gone")
            if (t.length > maxBytes) throw DocumentTooLargeException(maxBytes)
            return t
        }
    }

    private fun useCase(text: String?, repo: FakeBackup = FakeBackup()) = ImportLinksUseCase(repo, FakeDocuments(text))

    @Test
    fun stashJsonCreatesCategories() = runTest {
        val repo = FakeBackup()
        val json = BackupFormats.toJson(listOf(PortableLink("https://a.dev", "A", category = "Dev")), Instant.EPOCH)
        val result = useCase(json, repo)("content://x")
        assertEquals(ImportResult.Done(ImportSummary(1, 0, 0)), result)
        assertEquals(true, repo.createCategories)
    }

    @Test
    fun bookmarksOnlyMapToExistingCategories() = runTest {
        val repo = FakeBackup()
        useCase("""<DL><DT><A HREF="https://a.dev">A</A></DL>""", repo)("content://x")
        assertEquals(false, repo.createCategories)
        assertEquals(listOf("https://a.dev"), repo.received.map { it.url })
    }

    @Test
    fun nonWebLinksAndRepeatsAreDropped() = runTest {
        val repo = FakeBackup()
        useCase("url\njavascript:alert(1)\nhttps://a.dev\nhttps://a.dev\n", repo)("content://x")
        assertEquals(listOf("https://a.dev"), repo.received.map { it.url })
    }

    @Test
    fun emptyAndBrokenFilesAreReported() = runTest {
        assertEquals(ImportResult.NothingFound, useCase("url\n")("content://x"))
        assertEquals(ImportResult.Unreadable, useCase(null)("content://x"))
        assertEquals(ImportResult.Unreadable, useCase("{ not json")("content://x"))
    }

    @Test
    fun summaryMessageReadsNaturally() {
        assertEquals("Imported 1 link", ImportSummary(1, 0, 0).message)
        assertEquals("Imported 3 links, skipped 2 already saved, added 1 category", ImportSummary(3, 2, 1).message)
    }

    @Test
    fun markdownIsDetectedAndCreatesCategories() = runTest {
        val repo = FakeBackup()
        val result = useCase("# Links\n\n## Dev\n- [Tool](https://tool.dev)\n", repo)("content://x")
        assertEquals(ImportResult.Done(ImportSummary(1, 0, 0)), result)
        assertEquals(listOf(PortableLink("https://tool.dev", "Tool", category = "Dev")), repo.received)
        assertEquals(true, repo.createCategories)
    }

    @Test
    fun hugeFilesAreRefusedBeforeReading() = runTest {
        val docs = FakeDocuments("x".repeat((MAX_IMPORT_BYTES + 1).toInt()))
        assertEquals(ImportResult.TooLarge, ImportLinksUseCase(FakeBackup(), docs)("content://x"))
        assertEquals(10L * 1024 * 1024, docs.maxBytes)
    }

    @Test
    fun binaryFilesAreNotLinksFiles() = runTest {
        val png = "\u0089PNG\r\n\u001A\n\u0000\u0000\u0000\rIHDR" + "\uFFFD".repeat(200)
        assertEquals(ImportResult.NotALinksFile, useCase(png)("content://x"))
        assertEquals(ImportResult.NotALinksFile, useCase("\uFFFD\uFFFDab\uFFFD\uFFFD\uFFFD")("content://x"))
    }

    @Test
    fun hugeTitlesAndDescriptionsAreCapped() = runTest {
        val repo = FakeBackup()
        useCase("url,title,description\nhttps://a.dev,${"t".repeat(5_000)},${"d".repeat(5_000)}\n", repo)("content://x")
        assertEquals(300, repo.received.single().title.length)
        assertEquals(1_000, repo.received.single().description?.length)
    }
}
