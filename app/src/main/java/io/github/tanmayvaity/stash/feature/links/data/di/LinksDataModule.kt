package io.github.tanmayvaity.stash.feature.links.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.links.data.LinkRepositoryImpl
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository

@Module
@InstallIn(SingletonComponent::class)
interface LinksDataModule {
    @Binds
    fun bindLinkRepository(impl: LinkRepositoryImpl): LinkRepository
}
