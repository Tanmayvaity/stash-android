package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons

/**
 * Material 3 Expressive filter button, built on [ToggleButton]: a 40dp tonal pill with no
 * outline while off, and a solid fill that morphs to the squarer checked shape, with a check
 * mark, while on. Pass [selectedContainer]/[selectedContent] for category-coloured buttons,
 * [dot] for a pastel colour dot while unselected, or [leading] for a custom icon.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StashFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainer: Color = MaterialTheme.colorScheme.primary,
    selectedContent: Color = MaterialTheme.colorScheme.onPrimary,
    dot: Color? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val hasLeading = selected || dot != null || leading != null
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier.heightIn(min = 40.dp),
        shapes = ToggleButtonDefaults.shapes(
            shape = CircleShape,
            pressedShape = RoundedCornerShape(8.dp),
            checkedShape = RoundedCornerShape(12.dp),
        ),
        colors = ToggleButtonDefaults.toggleButtonColors(
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurfaceVariant,
            checkedContainerColor = selectedContainer,
            checkedContentColor = selectedContent,
        ),
        contentPadding = PaddingValues(start = if (hasLeading) 12.dp else 16.dp, end = 16.dp),
    ) {
        if (hasLeading) {
            AnimatedContent(
                targetState = selected,
                transitionSpec = { (fadeIn() + scaleIn()) togetherWith (fadeOut() + scaleOut()) },
                contentAlignment = Alignment.Center,
                label = "filter-leading",
                modifier = Modifier.padding(end = 8.dp),
            ) { checked ->
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    when {
                        checked -> Icon(StashIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        leading != null -> leading()
                        dot != null -> Box(Modifier.size(10.dp).background(dot, CircleShape))
                    }
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}
