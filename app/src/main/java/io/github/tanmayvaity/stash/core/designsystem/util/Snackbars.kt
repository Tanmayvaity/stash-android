package io.github.tanmayvaity.stash.core.designsystem.util

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf

/** App-wide snackbar host so any screen can show short confirmations such as "Link copied". */
val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }
