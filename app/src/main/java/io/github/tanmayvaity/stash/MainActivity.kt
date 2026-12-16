package io.github.tanmayvaity.stash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.ObserveThemeModeUseCase
import io.github.tanmayvaity.stash.feature.settings.presentation.setThemedContent
import io.github.tanmayvaity.stash.navigation.StashApp
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var observeThemeMode: ObserveThemeModeUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setThemedContent(observeThemeMode()) {
            StashApp()
        }
    }
}
