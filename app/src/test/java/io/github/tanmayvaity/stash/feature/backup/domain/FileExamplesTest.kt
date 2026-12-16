package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportedLinks
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.FileExamples
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FileExamplesTest {
    private class Capture : BackupRepository {
        var received: List<PortableLink> = emptyList()
        override suspend fun exportLinks() = emptyList<PortableLink>()
        override suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean): ImportedLinks {
            received = links
            return ImportedLinks(links.size, 0, 0)
        }
        override suspend fun sortImportedLink(linkId: Long, categoryId: Long, autoSorted: Boolean) = true
    }

    private class Docs(private val text: String) : DocumentStore {
        override suspend fun write(uri: String, text: String) = Unit
        override suspend fun read(uri: String, maxBytes: Long) = text
    }

    @Test
    fun everyExampleImportsBothSampleLinks() = runTest {
        ImportFormat.entries.forEach { format ->
            val repo = Capture()
            val result = ImportLinksUseCase(repo, Docs(FileExamples.of(format)))("content://example")
            assertTrue("$format: $result", result is ImportResult.Done)
            assertEquals(
                "$format",
                listOf("https://developer.android.com/compose", "https://m3.material.io"),
                repo.received.map { it.url },
            )
        }
    }

    @Test
    fun exportExamplesComeFromTheExportCode() {
        assertTrue(FileExamples.of(ImportFormat.Csv).startsWith("url,title,description,category,tags,saved_at"))
        assertTrue(FileExamples.of(ImportFormat.Html).startsWith("<!DOCTYPE NETSCAPE-Bookmark-file-1>"))
        assertTrue(FileExamples.of(ImportFormat.Markdown).startsWith("# Stash links"))
        assertTrue(FileExamples.of(ImportFormat.Json).contains("\"app\": \"Stash\""))
    }
}
