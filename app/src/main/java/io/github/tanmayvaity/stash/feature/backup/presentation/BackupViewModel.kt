package io.github.tanmayvaity.stash.feature.backup.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSortState
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ExportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportLinksUseCase
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.ImportResult
import io.github.tanmayvaity.stash.feature.backup.domain.usecase.SortImportedLinksUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Export and import of links to files the user picks. The file pickers live in the UI. */
@HiltViewModel
class BackupViewModel @Inject constructor(
    private val exportLinks: ExportLinksUseCase,
    private val importLinks: ImportLinksUseCase,
    private val sortImportedLinks: SortImportedLinksUseCase,
) : ViewModel() {

    /** Progress of auto-sorting imported links, which goes on after this screen closes. */
    val sorting: StateFlow<ImportSortState> = sortImportedLinks.state

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun fileName(format: ExportFormat): String = exportLinks.fileName(format)

    fun onExport(format: ExportFormat, uri: String) = run {
        val count = exportLinks(format, uri)
        if (count == 1) "Exported 1 link" else "Exported $count links"
    }

    fun onImport(uri: String) = run {
        when (val result = importLinks(uri)) {
            is ImportResult.Done -> {
                val sorting = sortImportedLinks(result.unsorted)
                if (sorting) "${result.summary.message}. Sorting ${result.unsorted.size} into categories" else result.summary.message
            }
            ImportResult.NothingFound -> "No links found in that file"
            ImportResult.Unreadable -> "Couldn't read that file"
            ImportResult.TooLarge -> "That file is too big to be a links file"
            ImportResult.NotALinksFile -> "That isn't a links file"
        }
    }

    private fun run(block: suspend () -> String) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            val message = runCatching { block() }.getOrElse { "Something went wrong. Try again." }
            _busy.value = false
            _messages.send(message)
        }
    }
}
