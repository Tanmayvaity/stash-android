package io.github.tanmayvaity.stash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import io.github.tanmayvaity.stash.core.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.feature.links.presentation.LinksActions
import io.github.tanmayvaity.stash.feature.links.presentation.LinksRoute

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StashTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    LinksRoute(actions = LinksActions(), contentPadding = padding)
                }
            }
        }
    }
}
