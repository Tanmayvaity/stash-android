package io.github.tanmayvaity.stash.feature.backup.domain

import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSortState
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportedLinks
import io.github.tanmayvaity.stash.feature.backup.domain.model.PortableLink
import io.github.tanmayvaity.stash.feature.backup.domain.model.UnsortedImport
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.SortImportedLinksUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.model.CategorySuggestion
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.save.domain.model.MatchStrength
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.TestData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SortImportedLinksUseCaseTest {
    private class FakeBackup : BackupRepository {
        val filed = mutableMapOf<Long, Pair<Long, Boolean>>()
        override suspend fun exportLinks() = emptyList<PortableLink>()
        override suspend fun importLinks(links: List<PortableLink>, createCategories: Boolean) = ImportedLinks(0, 0, 0)
        override suspend fun sortImportedLink(linkId: Long, categoryId: Long, autoSorted: Boolean): Boolean {
            filed[linkId] = categoryId to autoSorted
            return true
        }
    }

    /** Sorts by domain: dev.to goes to Dev by site rule, openai.com to AI by keywords, others nowhere. */
    private class FakeClassifier : LinkClassifier {
        val asked = mutableListOf<String>()
        override suspend fun classify(link: LinkToClassify, categories: List<Category>): CategorySuggestion? {
            asked += link.domain
            return when (link.domain) {
                "dev.to" -> CategorySuggestion(TestData.dev, MatchStrength.Strong, "rule", fromSiteRule = true)
                "openai.com" -> CategorySuggestion(TestData.ai, MatchStrength.Strong, "model")
                "broken.example" -> error("model crashed")
                else -> null
            }
        }
    }

    private fun unsorted(id: Long, domain: String) = UnsortedImport(id, "https://$domain/$id", domain, "Title $id", null)

    private fun TestScope.useCase(
        backup: FakeBackup = FakeBackup(),
        classifier: FakeClassifier = FakeClassifier(),
        settings: UserSettings = UserSettings(),
    ) = SortImportedLinksUseCase(
        repository = backup,
        categories = FakeCategoryRepository(),
        classifier = classifier,
        saveOptions = GetSaveOptionsUseCase(FakeSettingsRepository(settings)),
        scope = backgroundScope as CoroutineScope,
    )

    @Test
    fun filesUnsortedImportsAndCountsWhatIsLeft() = runTest {
        val backup = FakeBackup()
        val sort = useCase(backup)

        assertTrue(sort(listOf(unsorted(1, "dev.to"), unsorted(2, "openai.com"), unsorted(3, "plain.example"))))
        runCurrent()

        assertEquals(mapOf(1L to (TestData.dev.id to false), 2L to (TestData.ai.id to true)), backup.filed)
        assertEquals(ImportSortState.Finished(sorted = 2, leftUnsorted = 1), sort.state.value)
    }

    @Test
    fun doesNothingWhenAutoSortIsOff() = runTest {
        val classifier = FakeClassifier()
        val sort = useCase(classifier = classifier, settings = UserSettings(autoSort = false))

        assertFalse(sort(listOf(unsorted(1, "dev.to"))))
        runCurrent()

        assertEquals(emptyList<String>(), classifier.asked)
        assertEquals(ImportSortState.Idle, sort.state.value)
    }

    @Test
    fun nothingToSortStaysIdle() = runTest {
        val sort = useCase()
        assertFalse(sort(emptyList()))
        assertEquals(ImportSortState.Idle, sort.state.value)
    }

    @Test
    fun keepsGoingWhenOneLinkFails() = runTest {
        val backup = FakeBackup()
        val sort = useCase(backup)

        sort(listOf(unsorted(1, "broken.example"), unsorted(2, "openai.com")))
        runCurrent()

        assertEquals(setOf(2L), backup.filed.keys)
        assertEquals(ImportSortState.Finished(sorted = 1, leftUnsorted = 1), sort.state.value)
    }

    @Test
    fun reportsProgressAndJoinsImportsMadeWhileRunning() = runTest {
        val sort = useCase()

        sort(listOf(unsorted(1, "openai.com"), unsorted(2, "plain.example")))
        sort(listOf(unsorted(3, "dev.to")))
        assertEquals(ImportSortState.Running(done = 0, total = 3, sorted = 0), sort.state.value)

        runCurrent()
        assertEquals(ImportSortState.Finished(sorted = 2, leftUnsorted = 1), sort.state.value)
    }
}
