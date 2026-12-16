package io.github.tanmayvaity.stash.feature.categories.domain

import app.cash.turbine.test
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.CreateCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.DeleteCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.ObserveCategoriesUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameCategoryUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.RenameResult
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetCategoryPinnedUseCase
import io.github.tanmayvaity.stash.feature.categories.domain.usecase.SetPinnedCategoriesUseCase
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.TestData.ai
import io.github.tanmayvaity.stash.testing.TestData.dev
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnsortedCategoryTest {
    private val categories = FakeCategoryRepository()
    private val settings = FakeSettingsRepository()

    @Test
    fun `lists end with Unsorted, with its link count and pin`() = runTest {
        val observe = ObserveCategoriesUseCase(categories, settings)
        categories.unsortedCount.value = 4
        observe().test {
            assertEquals(listOf(dev, ai, Category.unsorted()), awaitItem())
            SetCategoryPinnedUseCase(categories, settings)(Category.UNSORTED_ID, true)
            assertEquals(Category.unsorted(pinned = true), awaitItem().last())
        }
        observe.withCounts().test {
            assertEquals(CategoryWithCount(Category.unsorted(pinned = true), 4), awaitItem().last())
        }
    }

    @Test
    fun `the home chooser pins Unsorted through settings`() = runTest {
        val pin = SetPinnedCategoriesUseCase(categories, settings)
        pin(setOf(ai.id, Category.UNSORTED_ID))
        assertEquals(listOf(false, true), categories.categories.value.map { it.pinned })
        assertTrue(settings.state.value.pinUnsorted)
        pin(setOf(dev.id))
        assertEquals(false, settings.state.value.pinUnsorted)
    }

    @Test
    fun `Unsorted can't be deleted, renamed or taken as a name`() = runTest {
        DeleteCategoryUseCase(categories)(Category.UNSORTED_ID)
        assertEquals(listOf(dev, ai), categories.categories.value)

        val rename = RenameCategoryUseCase(categories)
        assertEquals(RenameResult.Unchangeable, rename(Category.UNSORTED_ID, "Inbox", colorIndex = 2))
        assertEquals(RenameResult.NameTaken, rename(dev.id, " unsorted "))
        assertEquals("Dev", categories.categories.value.first().name)

        // Typing "Unsorted" as a new category picks Unsorted instead of making a second one.
        assertEquals(CreateCategoryResult.AlreadyExists(Category.unsorted()), CreateCategoryUseCase(categories)("UNSORTED"))
        assertEquals(2, categories.categories.value.size)
    }
}
