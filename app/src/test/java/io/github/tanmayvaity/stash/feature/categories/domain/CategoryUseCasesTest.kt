package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameResult
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSiteRuleRepository
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import io.github.tanmayvaity.stash.testing.TestData.videos
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryUseCasesTest {
    private val categories = FakeCategoryRepository()
    private val rules = FakeSiteRuleRepository()

    @Test
    fun `rename trims and refuses names used by another category`() = runTest {
        val rename = RenameCategoryUseCase(categories)
        assertEquals(RenameResult.NameTaken, rename(dev.id, "ai"))
        assertEquals(RenameResult.Renamed, rename(dev.id, "DEV")) // own name, other case
        assertEquals(RenameResult.Renamed, rename(dev.id, "  Code  "))
        assertEquals("Code", categories.categories.value.first { it.id == dev.id }.name)
        assertEquals(RenameResult.BlankName, rename(ai.id, " "))
    }

    @Test
    fun `site rules accept domains or urls`() = runTest {
        val add = AddSiteRuleUseCase(rules)
        assertEquals(AddSiteRuleResult.Added("youtube.com"), add("https://www.YouTube.com/watch?v=1", videos.id))
        assertEquals(AddSiteRuleResult.Added("arxiv.org"), add("arxiv.org", ai.id))
        assertEquals(AddSiteRuleResult.InvalidSite, add("not a site", ai.id))
        assertEquals(AddSiteRuleResult.InvalidSite, add("localhost", ai.id))
        assertEquals(listOf("youtube.com", "arxiv.org"), rules.rules.value.map { it.domain })
    }

    @Test
    fun `adding a rule for the same site replaces it`() = runTest {
        val add = AddSiteRuleUseCase(rules)
        add("youtube.com", videos.id)
        add("youtube.com", dev.id)
        assertEquals(listOf(dev), rules.rules.value.map { it.category })
    }
}
