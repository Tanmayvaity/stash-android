package io.github.tanmayvaity.stash.feature.settings.presentation

import android.graphics.Color
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.settings.domain.Appearance
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Resolves the picked [ThemeMode] to light or dark, following the phone for [ThemeMode.System]. */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

/**
 * Sets the activity's content inside [StashTheme] using the stored appearance. The first frame
 * waits until it is read, so a dark choice never flashes light (or the other way) and wallpaper
 * colours never flash monochrome, and the status and navigation bar icons follow the chosen
 * theme rather than the phone's.
 */
fun ComponentActivity.setThemedContent(appearance: Flow<Appearance>, content: @Composable () -> Unit) {
    var ready = false
    val root = findViewById<View>(android.R.id.content)
    root.viewTreeObserver.addOnPreDrawListener(
        object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (!ready) return false
                root.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        },
    )
    setContent {
        val current by appearance.collectAsStateWithLifecycle(initialValue = null)
        val picked = current ?: return@setContent
        val dark = picked.themeMode.isDark()
        DisposableEffect(dark) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { dark },
            )
            ready = true
            onDispose {}
        }
        StashTheme(
            darkTheme = dark,
            wallpaperColors = picked.colorStyle == ColorStyle.Wallpaper,
            gruvbox = picked.colorStyle == ColorStyle.Gruvbox,
            content = content,
        )
    }
}

// The scrims androidx.activity uses by default for three-button navigation.
private val LightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DarkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
