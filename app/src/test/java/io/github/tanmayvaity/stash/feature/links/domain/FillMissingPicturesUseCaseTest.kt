package io.github.tanmayvaity.stash.feature.links.domain

import io.github.tanmayvaity.stash.feature.links.domain.usecase.FillMissingPicturesUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.TestData.link
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FillMissingPicturesUseCaseTest {
    private val fetched = mutableListOf<String>()
    private val fetcher = object : LinkPreviewFetcher {
        override suspend fun fetch(url: String): LinkPreview? {
            fetched += url
            if ("broken" in url) return null
            return LinkPreview(null, null, null, null, imageUrl = "$url/cover.png")
        }
    }

    @Test
    fun `checks every link once, keeping pictures found and skipping failures next time`() = runTest {
        val links = FakeLinkRepository(
            listOf(
                link(1, domain = "a.dev"),
                link(2, domain = "broken.dev"),
                link(3, domain = "c.dev", imageUrl = "https://c.dev/already.png"),
                link(4, domain = "d.dev"),
                link(5, domain = "e.dev"),
            ),
        )
        val fill = FillMissingPicturesUseCase(links, fetcher)

        assertEquals(4, fill(batchSize = 3))
        assertEquals("https://a.dev/1/cover.png", links.getLink(1)?.imageUrl)
        assertEquals(null, links.getLink(2)?.imageUrl)
        assertEquals("https://c.dev/already.png", links.getLink(3)?.imageUrl)
        assertEquals(4, fetched.size)

        assertEquals(0, fill())
        assertEquals(4, fetched.size)
    }
}
