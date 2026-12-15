package io.github.tanmayvaity.stash.feature.save.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.save.data.OkHttpLinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.data.OnDeviceAiLinkClassifier
import io.github.tanmayvaity.stash.feature.save.data.SaveRepositoryImpl
import io.github.tanmayvaity.stash.feature.save.domain.LinkClassifier
import io.github.tanmayvaity.stash.feature.save.domain.LinkPreviewFetcher
import io.github.tanmayvaity.stash.feature.save.domain.SaveRepository

@Module
@InstallIn(SingletonComponent::class)
interface SaveDataModule {
    @Binds fun bindClassifier(impl: OnDeviceAiLinkClassifier): LinkClassifier

    @Binds fun bindPreviewFetcher(impl: OkHttpLinkPreviewFetcher): LinkPreviewFetcher

    @Binds fun bindSaveRepository(impl: SaveRepositoryImpl): SaveRepository
}
