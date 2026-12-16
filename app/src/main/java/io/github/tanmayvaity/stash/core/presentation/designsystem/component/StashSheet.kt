package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Drag handle shared by every bottom sheet in the app. */
@Composable
fun SheetHandle() {
    Box(
        Modifier
            .padding(top = 16.dp, bottom = 18.dp)
            .width(32.dp)
            .height(4.dp)
            .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp)),
    )
}

/**
 * Modal bottom sheet that replaces the app's dialogs: drag handle, title, optional supporting
 * text and [content], then a full-width primary action over a full-width Cancel button. The
 * sheet animates away before [onConfirm] or [onDismiss] runs. [content] gets `hideThen`, which
 * does the same for actions inside it, such as picking a row. With [destructive] the primary
 * action uses the error colours, and [confirmIcon] puts an icon before its label. Leave [confirmLabel] null for a sheet with only Cancel.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StashActionSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    confirmLabel: String? = null,
    confirmIcon: ImageVector? = null,
    onConfirm: () -> Unit = {},
    confirmEnabled: Boolean = true,
    destructive: Boolean = false,
    dismissLabel: String = "Cancel",
    sheetGesturesEnabled: Boolean = true,
    content: @Composable ColumnScope.(hideThen: (() -> Unit) -> Unit) -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val hideThen: (() -> Unit) -> Unit = { action ->
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = colors.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetHandle() },
        sheetGesturesEnabled = sheetGesturesEnabled,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            if (supportingText != null) {
                Text(
                    supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Column(
                Modifier.padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) { content(hideThen) }

            Column(
                Modifier.padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (confirmLabel != null) {
                    Button(
                        onClick = { hideThen(onConfirm) },
                        enabled = confirmEnabled,
                        shapes = ButtonDefaults.shapes(),
                        colors = if (destructive) {
                            ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    ) {
                        if (confirmIcon != null) {
                            Icon(confirmIcon, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(20.dp))
                        }
                        Text(confirmLabel, style = MaterialTheme.typography.titleSmall)
                    }
                }
                TextButton(
                    onClick = { hideThen(onDismiss) },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) { Text(dismissLabel, style = MaterialTheme.typography.titleSmall) }
            }
        }
    }
}
