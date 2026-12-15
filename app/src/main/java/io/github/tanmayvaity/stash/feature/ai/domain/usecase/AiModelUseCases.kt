package io.github.tanmayvaity.stash.feature.ai.domain.usecase

import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.domain.ModelDownload
import io.github.tanmayvaity.stash.feature.ai.domain.OnDeviceModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAiAvailabilityUseCase @Inject constructor(private val model: OnDeviceModel) {
    val modelName: String get() = model.displayName

    suspend operator fun invoke(): AiAvailability = model.availability()
}

class DownloadAiModelUseCase @Inject constructor(private val model: OnDeviceModel) {
    operator fun invoke(): Flow<ModelDownload> = model.download()
}
