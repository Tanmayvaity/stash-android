package io.github.tanmayvaity.stash.feature.backup.domain.usecase

import io.github.tanmayvaity.stash.core.domain.coroutines.ApplicationScope
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSortState
import io.github.tanmayvaity.stash.feature.backup.domain.model.UnsortedImport
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.model.LinkToClassify
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.GetSaveOptionsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Files imported links that came in without a category, the same way a shared link is sorted:
 * site rules first, then the on-device model when it is on and ready, then keywords.
 *
 * The model takes a few seconds per link, so sorting runs in the background, one link at a time,
 * in a scope that outlives the screen. [state] reports progress. Imports made while sorting runs
 * are added to the same run.
 */
@Singleton
class SortImportedLinksUseCase @Inject constructor(
    private val repository: BackupRepository,
    private val categories: CategoryRepository,
    private val classifier: LinkClassifier,
    private val saveOptions: GetSaveOptionsUseCase,
    @ApplicationScope scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<ImportSortState>(ImportSortState.Idle)
    val state: StateFlow<ImportSortState> = _state.asStateFlow()

    private val queue = Channel<List<UnsortedImport>>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (batch in queue) sort(batch)
        }
    }

    /**
     * Queues [links] for sorting. Returns false, and sorts nothing, when there is nothing to sort
     * or "Auto-sort new links" is off.
     */
    suspend operator fun invoke(links: List<UnsortedImport>): Boolean {
        if (links.isEmpty() || !saveOptions().autoSort) return false
        _state.update { current ->
            if (current is ImportSortState.Running) {
                current.copy(total = current.total + links.size)
            } else {
                ImportSortState.Running(done = 0, total = links.size, sorted = 0)
            }
        }
        queue.send(links)
        return true
    }

    private suspend fun sort(batch: List<UnsortedImport>) {
        val all = categories.observeCategories().first()
        for (link in batch) {
            val sorted = sortOne(link, all)
            _state.update { current ->
                val running = current as? ImportSortState.Running ?: return@update current
                val next = running.copy(done = running.done + 1, sorted = running.sorted + if (sorted) 1 else 0)
                if (next.done >= next.total) ImportSortState.Finished(next.sorted, next.total - next.sorted) else next
            }
        }
    }

    private suspend fun sortOne(link: UnsortedImport, all: List<Category>): Boolean = try {
        val suggestion = classifier.classify(
            LinkToClassify(link.url, link.domain, link.title, link.description),
            all,
        )
        suggestion != null &&
            repository.sortImportedLink(link.id, suggestion.category.id, autoSorted = !suggestion.fromSiteRule)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }
}
