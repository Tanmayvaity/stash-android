package io.github.tanmayvaity.stash.feature.browser.data

import android.content.Context
import android.content.pm.PackageManager
import android.webkit.WebView
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The in-app browser uses the classic android.webkit.WebView, so it works wherever a WebView
 * provider is installed and enabled. Some devices (and work profiles) ship without one.
 */
@Singleton
class SystemWebViewInAppBrowserSupport @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : InAppBrowserSupport {
    override val isSupported: Boolean by lazy {
        runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_WEBVIEW) &&
                WebView.getCurrentWebViewPackage() != null
        }.getOrDefault(false)
    }
}
