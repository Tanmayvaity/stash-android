package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors

/** Small pastel tag with a colour dot naming a category; shows the auto-sort mark when [autoSorted]. */
@Composable
fun CategoryTag(
    name: String,
    colors: CategoryColors,
    modifier: Modifier = Modifier,
    autoSorted: Boolean = false,
    height: Dp = 28.dp,
) {
    Row(
        modifier = modifier
            .height(height)
            .background(colors.container, RoundedCornerShape(if (height > 28.dp) 10.dp else 8.dp))
            .padding(horizontal = if (height > 28.dp) 12.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(8.dp).background(colors.accent, CircleShape))
        Text(
            text = name,
            style = if (height > 28.dp) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
            color = colors.onContainer,
            maxLines = 1,
        )
        if (autoSorted) {
            Icon(
                StashIcons.AutoSort,
                contentDescription = "Auto-sorted",
                tint = colors.onContainer,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
