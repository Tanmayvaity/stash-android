package io.github.tanmayvaity.stash.feature.ai.presentation

import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability

data class OnDeviceAiUiState(
    val modelName: String = "Gemini Nano",
    val availability: AiAvailability = AiAvailability.Checking,
    val bytesDone: Long = 0,
    val bytesTotal: Long? = null,
    val downloadFailed: Boolean = false,
) {
    /** Whether the switch shows as on, given the user's setting. */
    fun isOn(enabled: Boolean): Boolean = enabled && when (availability) {
        AiAvailability.Available, AiAvailability.Downloading, AiAvailability.Checking -> true
        AiAvailability.Downloadable, AiAvailability.Unavailable -> false
    }

    fun subtitle(enabled: Boolean): String = when (availability) {
        AiAvailability.Checking -> "Checking this phone…"
        AiAvailability.Available ->
            if (enabled) "$modelName sorts links on this phone. Nothing is sent anywhere."
            else "Off. Site rules and keywords sort your links."
        AiAvailability.Downloading -> "Downloading $modelName… ${progressLabel()}".trimEnd()
        AiAvailability.Downloadable ->
            if (downloadFailed) "Download didn't finish. Turn on to try again."
            else "Turn on to download $modelName once. It stays on this phone."
        AiAvailability.Unavailable -> "This phone can't run $modelName. Site rules and keywords sort your links."
    }

    private fun progressLabel(): String {
        val total = bytesTotal
        return when {
            total != null && total > 0 -> "${(bytesDone * 100 / total).coerceIn(0, 100)}%"
            bytesDone > 0 -> "${bytesDone / 1_000_000} MB"
            else -> ""
        }
    }
}
