package io.github.tanmayvaity.stash.feature.save.domain

import io.github.tanmayvaity.stash.feature.save.domain.model.NewLink
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveLinkUseCase
import io.github.tanmayvaity.stash.feature.save.domain.usecase.SaveResult
import io.github.tanmayvaity.stash.testing.TestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveLinkUseCaseTest {
    private val repo = mockk<SaveRepository>()
    private val save = SaveLinkUseCase(repo)
    private val newLink = NewLink("https://a.dev/x", "a.dev", "  ", null, 1, true, listOf("rust", "rust"))

    @Test
    fun `saves with a fallback title and unique tags`() = runTest {
        val saved = slot<NewLink>()
        coEvery { repo.findByUrl(any()) } returns null
        coEvery { repo.save(capture(saved)) } returns 42

        assertEquals(SaveResult.Saved(42), save(newLink))
        assertEquals("a.dev", saved.captured.title)
        assertEquals(listOf("rust"), saved.captured.tags)
    }

    @Test
    fun `reports duplicates without saving`() = runTest {
        val existing = TestData.link(7)
        coEvery { repo.findByUrl(any()) } returns existing

        assertEquals(SaveResult.Duplicate(existing), save(newLink))
        coVerify(exactly = 0) { repo.save(any()) }
    }
}
