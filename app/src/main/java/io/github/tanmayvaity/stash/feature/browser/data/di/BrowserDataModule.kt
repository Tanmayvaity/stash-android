package io.github.tanmayvaity.stash.feature.browser.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.tanmayvaity.stash.feature.browser.data.WebFeatureInAppBrowserSupport
import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport

@Module
@InstallIn(SingletonComponent::class)
interface BrowserDataModule {
    @Binds
    fun bindInAppBrowserSupport(impl: WebFeatureInAppBrowserSupport): InAppBrowserSupport
}
