package io.github.tanmayvaity.stash.core.data.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.core.data.database.SeedCallback
import io.github.tanmayvaity.stash.core.data.database.StashDatabase
import io.github.tanmayvaity.stash.core.data.database.dao.CategoryDao
import io.github.tanmayvaity.stash.core.data.database.dao.LinkDao
import io.github.tanmayvaity.stash.core.data.database.dao.SiteRuleDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StashDatabase =
        Room.databaseBuilder(context, StashDatabase::class.java, StashDatabase.NAME)
            .addCallback(SeedCallback)
            .build()

    @Provides fun provideLinkDao(db: StashDatabase): LinkDao = db.linkDao()

    @Provides fun provideCategoryDao(db: StashDatabase): CategoryDao = db.categoryDao()

    @Provides fun provideSiteRuleDao(db: StashDatabase): SiteRuleDao = db.siteRuleDao()
}
