package io.github.tanmayvaity.stash.core.presentation.designsystem.util

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** App-wide snackbar host so any screen can show short confirmations such as "Link copied". */
val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }

/**
 * A snackbar that always has a close (X) button, next to its action if it has one (Undo, Save).
 * Plain confirmations still time out on their own, so the X is a shortcut rather than required.
 */
@Composable
fun DismissableSnackbar(data: SnackbarData) {
    Snackbar(
        snackbarData = object : SnackbarData by data {
            override val visuals: SnackbarVisuals = object : SnackbarVisuals by data.visuals {
                override val withDismissAction: Boolean = true
            }
        },
    )
}
