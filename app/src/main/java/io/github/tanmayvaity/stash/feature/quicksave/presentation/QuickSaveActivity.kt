package io.github.tanmayvaity.stash.feature.quicksave.presentation

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.withCreationCallback
import io.github.tanmayvaity.stash.MainActivity
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.ObserveThemeModeUseCase
import io.github.tanmayvaity.stash.feature.settings.presentation.setThemedContent
import javax.inject.Inject
import io.github.tanmayvaity.stash.core.designsystem.component.SheetHandle
import kotlinx.coroutines.launch

/**
 * Entry point for "Share → Stash" from other apps. Shows a bottom sheet over the other app,
 * saves the link right away and lets the user change its category.
 */
@AndroidEntryPoint
class QuickSaveActivity : ComponentActivity() {
    @Inject lateinit var observeThemeMode: ObserveThemeModeUseCase

    private val viewModel: QuickSaveViewModel by viewModels(
        extrasProducer = {
            defaultViewModelCreationExtras.withCreationCallback<QuickSaveViewModel.Factory> { factory ->
                factory.create(
                    sharedText = intent.getStringExtra(Intent.EXTRA_TEXT),
                    sharedSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT),
                )
            }
        },
    )

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val source = sourceLabel()
        setThemedContent(observeThemeMode()) {
            run {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val scope = rememberCoroutineScope()
                val close: () -> Unit = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { finish() }
                }
                ModalBottomSheet(
                    onDismissRequest = { finish() },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    dragHandle = { SheetHandle() },
                ) {
                    QuickSaveSheetContent(
                        state = state,
                        sourceLabel = source,
                        onClose = close,
                        onOpenStash = {
                            startActivity(
                                Intent(this@QuickSaveActivity, MainActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                            )
                            finish()
                        },
                        onToggleChange = viewModel::onToggleChange,
                        onCategoryPicked = viewModel::onCategoryPicked,
                    )
                }
            }
        }
    }

    /** "Shared from Chrome" when Android tells us the sending app, otherwise a generic label. */
    private fun sourceLabel(): String {
        val pkg = referrer?.takeIf { it.scheme == "android-app" }?.host
        val label = pkg?.takeIf { it != packageName }?.let {
            try {
                packageManager.getApplicationLabel(packageManager.getApplicationInfo(it, 0)).toString()
            } catch (_: PackageManager.NameNotFoundException) {
                null
            }
        }
        return if (label != null) "Shared from $label" else "Shared from another app"
    }
}
