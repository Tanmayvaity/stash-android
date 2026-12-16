package io.github.tanmayvaity.stash.feature.links.data

import io.github.tanmayvaity.stash.core.domain.coroutines.ApplicationScope
import io.github.tanmayvaity.stash.core.domain.network.NetworkStatus
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.links.domain.usecase.FillMissingPicturesUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fills in page pictures for older links in the background, while the app is running, only when
 * the Previews layout is in use, "Fetch link previews" is on, and the phone is on an unmetered
 * network. Stops the moment any of those changes, and starts again when they hold or links arrive.
 */
@Singleton
class PagePictureBackfill @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val settings: SettingsRepository,
    private val network: NetworkStatus,
    private val links: LinkRepository,
    private val fillMissingPictures: FillMissingPicturesUseCase,
) {
    private val started = AtomicBoolean(false)

    fun start() {
        if (!started.compareAndSet(false, true)) return
        scope.launch {
            val wanted = settings.settings
                .map { it.fetchPreviews && it.linkLayout == LinkLayout.Previews }
                .distinctUntilChanged()
            combine(wanted, network.unmetered, links.observeLinkCount()) { on, free, _ -> on && free }
                .collectLatest { run -> if (run) fillMissingPictures() }
        }
    }
}
