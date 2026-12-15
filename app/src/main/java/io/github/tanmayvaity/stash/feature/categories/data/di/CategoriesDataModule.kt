package io.github.tanmayvaity.stash.feature.categories.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.categories.data.CategoryRepositoryImpl
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository

@Module
@InstallIn(SingletonComponent::class)
interface CategoriesDataModule {
    @Binds
    fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository
}
