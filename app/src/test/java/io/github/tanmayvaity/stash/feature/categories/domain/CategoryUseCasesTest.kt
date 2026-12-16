package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.AddSiteRuleUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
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
    fun `rename can change the colour too`() = runTest {
        val rename = RenameCategoryUseCase(categories)
        assertEquals(RenameResult.Renamed, rename(dev.id, "Dev", colorIndex = 4))
        assertEquals(4, categories.categories.value.first { it.id == dev.id }.colorIndex)
        assertEquals(RenameResult.Renamed, rename(dev.id, "Code"))
        assertEquals(4, categories.categories.value.first { it.id == dev.id }.colorIndex)
        assertEquals(RenameResult.NameTaken, rename(dev.id, "AI", colorIndex = 1))
        assertEquals(4, categories.categories.value.first { it.id == dev.id }.colorIndex)
    }

    @Test
    fun `create uses the picked colour`() = runTest {
        val create = CreateCategoryUseCase(categories)
        val result = create("Recipes", colorIndex = 3) as CreateCategoryResult.Created
        assertEquals(3, result.category.colorIndex)
        val custom = create("Music", colorIndex = 1, colorArgb = 0xFFFF6600.toInt()) as CreateCategoryResult.Created
        assertEquals(0xFFFF6600.toInt(), custom.category.colorArgb)
    }

    @Test
    fun `edit sets or clears a picked colour`() = runTest {
        val rename = RenameCategoryUseCase(categories)
        rename(dev.id, "Dev", colorIndex = 0, colorArgb = 0xFF00AA88.toInt())
        assertEquals(0xFF00AA88.toInt(), categories.categories.value.first { it.id == dev.id }.colorArgb)
        rename(dev.id, "Dev", colorIndex = 2)
        val updated = categories.categories.value.first { it.id == dev.id }
        assertEquals(2, updated.colorIndex)
        assertEquals(null, updated.colorArgb)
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
