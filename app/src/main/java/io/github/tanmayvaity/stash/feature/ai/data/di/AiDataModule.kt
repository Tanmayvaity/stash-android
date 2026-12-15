package io.github.tanmayvaity.stash.feature.ai.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.ai.data.MlKitOnDeviceModel
import io.github.tanmayvaity.stash.feature.ai.domain.OnDeviceModel

@Module
@InstallIn(SingletonComponent::class)
interface AiDataModule {
    @Binds fun bindOnDeviceModel(impl: MlKitOnDeviceModel): OnDeviceModel
}
