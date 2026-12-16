package io.github.tanmayvaity.stash.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons

private val TopLevelDestination.icon: ImageVector
    get() = when (this) {
        TopLevelDestination.Links -> StashIcons.Link
        TopLevelDestination.Categories -> StashIcons.Categories
        TopLevelDestination.Settings -> StashIcons.Settings
    }

private val TopLevelDestination.label: String get() = name

/** Bottom bar from the mockup: grey container with a black pill indicator behind the active icon. */
@Composable
fun StashNavigationBar(
    current: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    NavigationBar(modifier = modifier, containerColor = colors.surfaceContainer, tonalElevation = 0.dp) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = destination == current
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(destination) },
                icon = { Icon(destination.icon, contentDescription = null, modifier = Modifier.size(22.dp)) },
                label = {
                    // Shrinks to fit rather than breaking "Categories" across lines with large text.
                    val style = MaterialTheme.typography.labelSmall
                    Text(
                        destination.label,
                        style = style,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = style.fontSize),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimary,
                    selectedTextColor = colors.onSurface,
                    indicatorColor = colors.primary,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}
