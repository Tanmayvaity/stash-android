package io.github.tanmayvaity.stash.feature.save.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashColors

private val FieldShape = RoundedCornerShape(28.dp)

/**
 * Material 3 Expressive link input: a pill-shaped filled container with no indicator line,
 * a round link badge, a clear button while there is text, and a shape-morphing Paste button.
 * It is filled and primary while the field is empty, and drops to tonal once a link is in.
 * The status line underneath animates in and out.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LinkField(
    value: String,
    onValueChange: (String) -> Unit,
    onPaste: () -> Unit,
    status: String?,
    statusIsError: Boolean,
    statusIsSuccess: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val textState = rememberTextFieldState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    // Text sent up to the ViewModel that it has not echoed back yet. While the user types fast,
    // the ViewModel can lag a few characters behind; those stale echoes must not overwrite the
    // field. Any other value (a paste, a reset) is an outside change and replaces the text.
    val pending = remember { ArrayDeque<String>() }

    LaunchedEffect(value) {
        val echoed = pending.indexOf(value)
        if (echoed >= 0) {
            repeat(echoed + 1) { pending.removeFirst() }
        } else if (textState.text.toString() != value) {
            pending.clear()
            textState.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }.drop(1).collect { text ->
            pending.addLast(text)
            currentOnValueChange(text)
        }
    }

    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val outlineColor by animateColorAsState(
        when {
            statusIsError -> colors.error
            focused -> colors.primary
            else -> Color.Transparent
        },
        label = "link-field-outline",
    )
    val outlineWidth by animateDpAsState(if (focused || statusIsError) 2.dp else 0.dp, label = "link-field-outline-width")
    val containerColor by animateColorAsState(
        if (focused) colors.surfaceContainerHighest else colors.surfaceContainerHigh,
        label = "link-field-container",
    )
    val empty = value.isEmpty()

    Column(modifier) {
        TextField(
            state = textState,
            placeholder = { Text("Paste or type a link") },
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = MaterialTheme.typography.bodyLarge,
            leadingIcon = {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerLowest,
                    contentColor = colors.onSurface,
                    modifier = Modifier.padding(start = 8.dp).size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(StashIcons.Link, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            },
            trailingIcon = {
                Row(
                    Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedVisibility(visible = !empty, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                        IconButton(onClick = { textState.setTextAndPlaceCursorAtEnd("") }) {
                            Icon(StashIcons.Close, contentDescription = "Clear link", modifier = Modifier.size(20.dp))
                        }
                    }
                    val pasteContainer by animateColorAsState(
                        if (empty) colors.primary else colors.secondaryContainer,
                        label = "paste-container",
                    )
                    val pasteContent by animateColorAsState(
                        if (empty) colors.onPrimary else colors.onSecondaryContainer,
                        label = "paste-content",
                    )
                    Button(
                        onClick = onPaste,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pasteContainer,
                            contentColor = pasteContent,
                        ),
                        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                        modifier = Modifier.heightIn(min = 40.dp),
                    ) {
                        Icon(StashIcons.Clipboard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Paste", modifier = Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            shape = FieldShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                errorContainerColor = containerColor,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
            ),
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .border(outlineWidth, outlineColor, FieldShape)
                .semantics { contentDescription = "Link" },
        )
        AnimatedVisibility(
            visible = status != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Row(
                Modifier.padding(start = 20.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val icon: ImageVector? = when {
                    statusIsSuccess -> StashIcons.Check
                    statusIsError -> StashIcons.Close
                    else -> null
                }
                val tint = when {
                    statusIsSuccess -> StashColors.Success
                    statusIsError -> colors.error
                    else -> colors.onSurfaceVariant
                }
                if (icon != null) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                Text(
                    status.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusIsError) colors.error else colors.onSurfaceVariant,
                )
            }
        }
    }
}
