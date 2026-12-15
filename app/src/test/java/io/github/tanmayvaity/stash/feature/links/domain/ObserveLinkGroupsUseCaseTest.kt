package io.github.tanmayvaity.stash.feature.links.domain

import app.cash.turbine.test
import io.github.tanmayvaity.stash.feature.links.domain.model.DateGroup
import io.github.tanmayvaity.stash.feature.links.domain.model.LinkFilter
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FilterLinksUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.GroupLinksByDateUseCase
import io.github.tanmayvaity.stash.feature.links.domain.usecase.ObserveLinkGroupsUseCase
import io.github.tanmayvaity.stash.testing.TestData
import io.github.tanmayvaity.stash.testing.TestData.link
import io.github.tanmayvaity.stash.testing.TestData.now
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveLinkGroupsUseCaseTest {
    @Test
    fun `re-emits when the query changes`() = runTest {
        val repo = mockk<LinkRepository> {
            every { observeLinks() } returns flowOf(
                listOf(link(1, title = "Rust"), link(2, title = "Kotlin", savedAt = now.minusDays(1).toInstant())),
            )
        }
        val query = MutableStateFlow("")
        val useCase = ObserveLinkGroupsUseCase(repo, FilterLinksUseCase(), GroupLinksByDateUseCase(TestData.clock))

        useCase(flowOf(LinkFilter.All), query).test {
            assertEquals(listOf(DateGroup.Today, DateGroup.Yesterday), awaitItem().map { it.group })
            query.value = "kotlin"
            assertEquals(listOf(DateGroup.Yesterday), awaitItem().map { it.group })
        }
    }
}
