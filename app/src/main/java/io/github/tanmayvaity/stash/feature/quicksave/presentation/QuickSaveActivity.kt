package io.github.tanmayvaity.stash.feature.quicksave.presentation

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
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
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.ObserveAppearanceUseCase
import io.github.tanmayvaity.stash.feature.settings.presentation.setThemedContent
import javax.inject.Inject
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SheetHandle
import kotlinx.coroutines.launch

/**
 * Entry point for "Share → Stash" from other apps. Shows a bottom sheet over the other app,
 * saves the link right away and lets the user change its category.
 */
@AndroidEntryPoint
class QuickSaveActivity : ComponentActivity() {
    @Inject lateinit var observeAppearance: ObserveAppearanceUseCase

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
        setThemedContent(observeAppearance()) {
            run {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val scope = rememberCoroutineScope()
                // Close (×), swipe down, tap outside and Back all discard: nothing is saved.
                val close: () -> Unit = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { finishWithConfirmation() }
                }
                ModalBottomSheet(
                    onDismissRequest = { finishWithConfirmation() },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    dragHandle = { SheetHandle() },
                ) {
                    QuickSaveSheetContent(
                        state = state,
                        sourceLabel = source,
                        onClose = close,
                        onConfirm = { viewModel.onConfirm(close) },
                        onOpenStash = {
                            viewModel.onOpenStash { url ->
                                startActivity(MainActivity.intent(this@QuickSaveActivity, saveUrl = url))
                                finish()
                            }
                        },
                        onToggleChange = viewModel::onToggleChange,
                        onCategoryPicked = viewModel::onCategoryPicked,
                        onCreateCategory = { name, color, argb -> viewModel.onCreateCategory(name, color, argb) },
                    )
                }
            }
        }
    }

    private var confirmed = false

    /**
     * Closes the sheet and, when Save was tapped, confirms it with a toast. The toast uses
     * the application context so it stays up over the other app after this activity finishes.
     */
    private fun finishWithConfirmation() {
        if (!confirmed) {
            confirmed = true
            viewModel.closingMessage()?.let { Toast.makeText(applicationContext, it, Toast.LENGTH_SHORT).show() }
        }
        finish()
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
