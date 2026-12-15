package io.github.tanmayvaity.stash.feature.ai.presentation

import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.ModelDownload
import io.github.tanmayvaity.stash.feature.ai.domain.usecase.DownloadAiModelUseCase
import io.github.tanmayvaity.stash.feature.ai.domain.usecase.GetAiAvailabilityUseCase
import io.github.tanmayvaity.stash.testing.FakeOnDeviceModel
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnDeviceAiViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val model = FakeOnDeviceModel()
    private fun viewModel() = OnDeviceAiViewModel(GetAiAvailabilityUseCase(model), DownloadAiModelUseCase(model))

    @Test
    fun reportsAvailabilityOnStart() = runTest {
        model.availability = AiAvailability.Unavailable
        val vm = viewModel()
        assertEquals(AiAvailability.Unavailable, vm.uiState.value.availability)
        assertEquals(
            "This phone can't run Gemini Nano. Site rules and keywords sort your links.",
            vm.uiState.value.subtitle(enabled = true),
        )
        assertFalse(vm.uiState.value.isOn(enabled = true))
    }

    @Test
    fun downloadEndsAvailable() = runTest {
        model.availability = AiAvailability.Downloadable
        val vm = viewModel()
        assertEquals("Turn on to download Gemini Nano once. It stays on this phone.", vm.uiState.value.subtitle(true))

        model.downloadSteps = listOf(ModelDownload.Progress(0, 2_000), ModelDownload.Progress(500, null), ModelDownload.Done)
        model.availability = AiAvailability.Available
        vm.onDownload()
        assertEquals(AiAvailability.Available, vm.uiState.value.availability)
        assertTrue(vm.uiState.value.isOn(enabled = true))
        assertEquals(
            "Gemini Nano sorts links on this phone. Nothing is sent anywhere.",
            vm.uiState.value.subtitle(enabled = true),
        )
    }

    @Test
    fun failedDownloadCanBeRetried() = runTest {
        model.availability = AiAvailability.Downloadable
        model.downloadSteps = listOf(ModelDownload.Progress(10, 100), ModelDownload.Failed("no network"))
        val vm = viewModel()
        vm.onDownload()
        assertEquals(AiAvailability.Downloadable, vm.uiState.value.availability)
        assertEquals("Download didn't finish. Turn on to try again.", vm.uiState.value.subtitle(true))
    }

    @Test
    fun progressIsShownAsPercent() {
        val state = OnDeviceAiUiState(availability = AiAvailability.Downloading, bytesDone = 250, bytesTotal = 1_000)
        assertEquals("Downloading Gemini Nano… 25%", state.subtitle(true))
        assertEquals("Downloading Gemini Nano…", state.copy(bytesTotal = null, bytesDone = 0).subtitle(true))
    }
}
