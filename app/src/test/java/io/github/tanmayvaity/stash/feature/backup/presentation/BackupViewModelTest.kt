package io.github.tanmayvaity.stash.feature.backup.presentation

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSortState
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportedLinks
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.model.UnsortedImport
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ExportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.SortImportedLinksUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.github.tanmayvaity.stash.feature.settings.presentation.label
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Clock

class BackupViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private class FakeBackup : BackupRepository {
        override suspend fun exportLinks() = emptyList<PortableLink>()
        override suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean) = ImportedLinks(
            imported = links.size,
            skipped = 0,
            newCategories = 0,
            unsorted = links.mapIndexed { i, l -> UnsortedImport(i + 1L, l.url, l.url.substringAfter("://").substringBefore('/'), l.title, null) },
        )
        override suspend fun sortImportedLink(linkId: Long, categoryId: Long, autoSorted: Boolean) = true
    }

    private class Documents(private val text: String) : DocumentStore {
        override suspend fun write(uri: String, text: String) = Unit
        override suspend fun read(uri: String, maxBytes: Long) = text
    }

    private object AiForOpenAi : LinkClassifier {
        override suspend fun classify(link: LinkToClassify, categories: List<Category>) =
            if (link.domain == "openai.com") CategorySuggestion(TestData.ai, MatchStrength.Strong, "model") else null
    }

    private val bookmarks = """<DL><DT><A HREF="https://openai.com/a">A</A><DT><A HREF="https://plain.example/b">B</A></DL>"""

    private fun TestScope.viewModel(settings: UserSettings = UserSettings()): BackupViewModel {
        val backup = FakeBackup()
        return BackupViewModel(
            ExportLinksUseCase(backup, Documents(""), Clock.systemUTC()),
            ImportLinksUseCase(backup, Documents(bookmarks)),
            SortImportedLinksUseCase(
                backup,
                FakeCategoryRepository(),
                AiForOpenAi,
                GetSaveOptionsUseCase(FakeSettingsRepository(settings)),
                backgroundScope as CoroutineScope,
            ),
        )
    }

    @Test
    fun importSortsNewUnsortedLinksInTheBackground() = runTest {
        val vm = viewModel()
        vm.onImport("content://bookmarks")
        assertEquals("Imported 2 links. Sorting 2 into categories", vm.messages.first())

        runCurrent()
        val done = vm.sorting.value
        assertEquals(ImportSortState.Finished(sorted = 1, leftUnsorted = 1), done)
        assertEquals("Sorted 1 link, 1 left in Unsorted", done.label())
    }

    @Test
    fun importWithAutoSortOffOnlyImports() = runTest {
        val vm = viewModel(UserSettings(autoSort = false))
        vm.onImport("content://bookmarks")
        assertEquals("Imported 2 links", vm.messages.first())
        runCurrent()
        assertEquals(ImportSortState.Idle, vm.sorting.value)
    }

    @Test
    fun importRowLabels() {
        assertNull(ImportSortState.Idle.label())
        assertEquals("Sorting imported links · 12 of 80", ImportSortState.Running(12, 80, 9).label())
        assertEquals("Sorted 64 links, 16 left in Unsorted", ImportSortState.Finished(64, 16).label())
        assertEquals("Sorted 5 links", ImportSortState.Finished(5, 0).label())
    }
}
