package io.github.tanmayvaity.stash.feature.ai.domain

import kotlinx.coroutines.flow.Flow

/** Whether the phone can run the on-device language model right now. */
enum class AiAvailability { Checking, Available, Downloadable, Downloading, Unavailable }

sealed interface ModelDownload {
    data class Progress(val bytesDone: Long, val bytesTotal: Long?) : ModelDownload
    data object Done : ModelDownload
    data class Failed(val reason: String?) : ModelDownload
}

/**
 * A small language model that runs entirely on the phone. Prompts never leave the device, and
 * there is no API key. Implementations must not throw from [availability].
 */
interface OnDeviceModel {
    /** Shown to the user, e.g. "Gemini Nano". */
    val displayName: String

    suspend fun availability(): AiAvailability

    /** Downloads the model weights once. The system shares them across apps. */
    fun download(): Flow<ModelDownload>

    /** Runs [prompt] and returns the model's text. Throws if the model fails. */
    suspend fun generate(prompt: String, maxOutputTokens: Int): String
}
