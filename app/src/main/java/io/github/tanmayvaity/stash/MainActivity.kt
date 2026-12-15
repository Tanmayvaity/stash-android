package io.github.tanmayvaity.stash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import io.github.tanmayvaity.stash.core.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.navigation.StashApp

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StashTheme {
                StashApp()
            }
        }
    }
}
