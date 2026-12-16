package io.github.tanmayvaity.stash.core.data.di

import dagger.Binds
import io.github.tanmayvaity.stash.core.data.network.AndroidNetworkStatus
import io.github.tanmayvaity.stash.core.domain.network.NetworkStatus
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface NetworkStatusModule {
    @Binds
    fun bindNetworkStatus(impl: AndroidNetworkStatus): NetworkStatus
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        // Some sites (Wikimedia among them) refuse OkHttp's default agent, including for page pictures.
        .addInterceptor { chain ->
            val request = chain.request()
            chain.proceed(
                if (request.header("User-Agent") != null) request
                else request.newBuilder().header("User-Agent", USER_AGENT).build(),
            )
        }
        .build()

    const val USER_AGENT = "Mozilla/5.0 (Linux; Android) Stash link preview"
}
