package io.github.tanmayvaity.stash.feature.ai.data

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.ModelDownload
import io.github.tanmayvaity.stash.feature.ai.domain.OnDeviceModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gemini Nano through ML Kit's GenAI Prompt API. The model runs in Android AICore, so it adds
 * nothing to the APK and is shared with other apps. On phones without AICore support,
 * [availability] reports Unavailable and Stash keeps sorting with site rules and keywords.
 */
@Singleton
class MlKitOnDeviceModel @Inject constructor() : OnDeviceModel {

    private val client: GenerativeModel by lazy { Generation.getClient() }

    override val displayName = "Gemini Nano"

    private var bytesToDownload: Long? = null

    override suspend fun availability(): AiAvailability = try {
        when (client.checkStatus()) {
            FeatureStatus.AVAILABLE -> AiAvailability.Available
            FeatureStatus.DOWNLOADABLE -> AiAvailability.Downloadable
            FeatureStatus.DOWNLOADING -> AiAvailability.Downloading
            else -> AiAvailability.Unavailable
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        // Missing AICore, an unsupported device or an old Play services build.
        AiAvailability.Unavailable
    }

    override fun download(): Flow<ModelDownload> = client.download()
        .map { status ->
            when (status) {
                is DownloadStatus.DownloadStarted -> {
                    bytesToDownload = status.bytesToDownload.takeIf { it > 0 }
                    ModelDownload.Progress(0, bytesToDownload)
                }
                is DownloadStatus.DownloadProgress -> ModelDownload.Progress(status.totalBytesDownloaded, bytesToDownload)
                is DownloadStatus.DownloadFailed -> ModelDownload.Failed(status.e.message)
                else -> ModelDownload.Done
            }
        }
        .catch { emit(ModelDownload.Failed(it.message)) }

    override suspend fun generate(prompt: String, maxOutputTokens: Int): String {
        val request = generateContentRequest(TextPart(prompt)) {
            temperature = 0f
            topK = 1
            candidateCount = 1
            this.maxOutputTokens = maxOutputTokens
        }
        return client.generateContent(request).candidates.firstOrNull()?.text.orEmpty()
    }
}
