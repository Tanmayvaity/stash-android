package io.github.tanmayvaity.stash.feature.categories.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.categories.data.CategoryRepositoryImpl
import io.github.tanmayvaity.stash.feature.categories.data.SiteRuleRepositoryImpl
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository

@Module
@InstallIn(SingletonComponent::class)
interface CategoriesDataModule {
    @Binds
    fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    fun bindSiteRuleRepository(impl: SiteRuleRepositoryImpl): SiteRuleRepository
}
