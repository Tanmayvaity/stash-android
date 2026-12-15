package io.github.tanmayvaity.stash.feature.categories.domain

import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateCategoryUseCaseTest {
    private val repo = FakeCategoryRepository()
    private val create = CreateCategoryUseCase(repo)

    @Test
    fun `creates with trimmed name and the next colour`() = runTest {
        val result = create("  Recipes   to try ") as CreateCategoryResult.Created
        assertEquals("Recipes to try", result.category.name)
        assertEquals(2, result.category.colorIndex)
        assertEquals("folder", result.category.iconKey)
        assertTrue(result.category in repo.categories.value)
    }

    @Test
    fun `finds existing names ignoring case`() = runTest {
        assertEquals(CreateCategoryResult.AlreadyExists(TestData.dev), create("DEV"))
    }

    @Test
    fun `rejects blank and long names`() = runTest {
        assertEquals(CreateCategoryResult.BlankName, create("   "))
        assertEquals(CreateCategoryResult.TooLong, create("x".repeat(25)))
    }
}
