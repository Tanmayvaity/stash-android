package io.github.tanmayvaity.stash.feature.backup.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.backup.data.ContentResolverDocumentStore
import io.github.tanmayvaity.stash.feature.backup.data.RoomBackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.BackupRepository
import io.github.tanmayvaity.stash.feature.backup.domain.DocumentStore

@Module
@InstallIn(SingletonComponent::class)
interface BackupDataModule {
    @Binds fun bindBackupRepository(impl: RoomBackupRepository): BackupRepository

    @Binds fun bindDocumentStore(impl: ContentResolverDocumentStore): DocumentStore
}
