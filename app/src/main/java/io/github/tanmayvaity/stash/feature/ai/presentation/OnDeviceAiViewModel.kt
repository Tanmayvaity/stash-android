package io.github.tanmayvaity.stash.feature.ai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.ModelDownload
import io.github.tanmayvaity.stash.feature.ai.domain.usecase.DownloadAiModelUseCase
import io.github.tanmayvaity.stash.feature.ai.domain.usecase.GetAiAvailabilityUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Whether the on-device model is ready, and its one-time download. */
@HiltViewModel
class OnDeviceAiViewModel @Inject constructor(
    private val getAvailability: GetAiAvailabilityUseCase,
    private val downloadModel: DownloadAiModelUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnDeviceAiUiState(modelName = getAvailability.modelName))
    val uiState: StateFlow<OnDeviceAiUiState> = _uiState.asStateFlow()

    private var download: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (download?.isActive == true) return
        viewModelScope.launch {
            val availability = getAvailability()
            _uiState.update { it.copy(availability = availability) }
            // Another app (or an earlier visit) may have started the download already.
            if (availability == AiAvailability.Downloading) onDownload()
        }
    }

    fun onDownload() {
        if (download?.isActive == true) return
        _uiState.update { it.copy(availability = AiAvailability.Downloading, downloadFailed = false) }
        download = viewModelScope.launch {
            downloadModel().collect { step ->
                when (step) {
                    is ModelDownload.Progress -> _uiState.update {
                        it.copy(bytesDone = step.bytesDone, bytesTotal = step.bytesTotal ?: it.bytesTotal)
                    }
                    ModelDownload.Done -> _uiState.update { it.copy(availability = getAvailability()) }
                    is ModelDownload.Failed -> _uiState.update {
                        it.copy(availability = AiAvailability.Downloadable, downloadFailed = true)
                    }
                }
            }
        }
    }
}
