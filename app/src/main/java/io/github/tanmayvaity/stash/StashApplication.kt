package io.github.tanmayvaity.stash

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import javax.inject.Inject

@HiltAndroidApp
class StashApplication : Application(), SingletonImageLoader.Factory {
    @Inject lateinit var okHttp: Lazy<OkHttpClient>

    /** Page pictures load through the app's own OkHttp client and are cached in memory and on disk. */
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttp.get() })) }
        .memoryCache { MemoryCache.Builder().maxSizePercent(context, 0.15).build() }
        .diskCache {
            DiskCache.Builder()
                .directory((context as Context).cacheDir.resolve("page_pictures"))
                .maxSizeBytes(64L * 1024 * 1024)
                .build()
        }
        .build()
}
