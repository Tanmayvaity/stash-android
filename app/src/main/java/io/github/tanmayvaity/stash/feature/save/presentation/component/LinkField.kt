package io.github.tanmayvaity.stash.feature.save.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.component.PillButton
import io.github.tanmayvaity.stash.core.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.designsystem.theme.StashColors

/** Filled "Link" field with a Paste button, and a status line underneath. */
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
    Column(modifier) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("Link") },
            singleLine = true,
            leadingIcon = { Icon(StashIcons.Link, contentDescription = null, modifier = Modifier.size(22.dp)) },
            trailingIcon = {
                PillButton(
                    text = "Paste",
                    onClick = onPaste,
                    height = 44.dp,
                    containerColor = colors.surfaceContainerHighest,
                    contentColor = colors.onSurface,
                    modifier = Modifier.padding(end = 6.dp),
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerHighest,
                unfocusedContainerColor = colors.surfaceContainerHighest,
                focusedIndicatorColor = colors.primary,
                unfocusedIndicatorColor = colors.primary,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.primary,
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                cursorColor = colors.primary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (status != null) {
            Row(
                Modifier.padding(start = 16.dp, top = 4.dp),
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
                if (icon != null) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                Text(
                    status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (statusIsError) colors.error else colors.onSurfaceVariant,
                )
            }
        }
    }
}
