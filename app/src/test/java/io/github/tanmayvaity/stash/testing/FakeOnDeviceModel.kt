package io.github.tanmayvaity.stash.testing

import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.ModelDownload
import io.github.tanmayvaity.stash.feature.ai.domain.OnDeviceModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeOnDeviceModel(
    var availability: AiAvailability = AiAvailability.Available,
    var answer: String = "None",
    var error: Exception? = null,
    var delayMs: Long = 0,
    var downloadSteps: List<ModelDownload> = listOf(ModelDownload.Done),
) : OnDeviceModel {
    val prompts = mutableListOf<String>()

    override val displayName = "Gemini Nano"

    override suspend fun availability() = availability

    override fun download(): Flow<ModelDownload> = flowOf(*downloadSteps.toTypedArray())

    override suspend fun generate(prompt: String, maxOutputTokens: Int): String {
        prompts += prompt
        if (delayMs > 0) delay(delayMs)
        error?.let { throw it }
        return answer
    }
}
