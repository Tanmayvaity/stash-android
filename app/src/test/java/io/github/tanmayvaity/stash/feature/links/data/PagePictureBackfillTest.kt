package io.github.tanmayvaity.stash.feature.links.data

import io.github.tanmayvaity.stash.core.domain.network.NetworkStatus
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FillMissingPicturesUseCase
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkPreview
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.TestData.link
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PagePictureBackfillTest {
    private val links = FakeLinkRepository(listOf(link(1), link(2)))
    private val settings = FakeSettingsRepository()
    private val unmetered = MutableStateFlow(true)
    private var fetches = 0
    private val fetcher = object : LinkPreviewFetcher {
        override suspend fun fetch(url: String): LinkPreview {
            fetches++
            return LinkPreview(null, null, null, null, imageUrl = "$url.png")
        }
    }

    private fun TestScope.backfill() = PagePictureBackfill(
        scope = backgroundScope,
        settings = settings,
        network = object : NetworkStatus { override val unmetered = this@PagePictureBackfillTest.unmetered },
        links = links,
        fillMissingPictures = FillMissingPicturesUseCase(links, fetcher),
    ).also { it.start() }

    @Test
    fun `waits for the previews layout and an unmetered network`() = runTest {
        unmetered.value = false
        backfill()
        runCurrent()
        assertEquals(0, fetches)

        settings.setLinkLayout(LinkLayout.Previews)
        runCurrent()
        assertEquals(0, fetches)

        unmetered.value = true
        runCurrent()
        assertEquals(2, fetches)
        assertEquals("https://example.com/1.png", links.getLink(1)?.imageUrl)
    }

    @Test
    fun `does nothing while link previews are turned off`() = runTest {
        settings.setLinkLayout(LinkLayout.Previews)
        settings.setToggle(Toggle.FetchPreviews, false)
        backfill()
        runCurrent()
        assertEquals(0, fetches)
    }
}
