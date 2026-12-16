package io.github.tanmayvaity.stash.feature.save.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.CategoryIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.feature.save.presentation.SuggestionUi

/**
 * The suggested category as a large selectable card; its corners morph from 16dp to 28dp and it
 * fills with the category colour when selected.
 */
@Composable
fun SuggestedCategoryCard(
    suggestion: SuggestionUi,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = suggestion.category.colors
    val radius by animateDpAsState(if (selected) 28.dp else 16.dp, tween(350), label = "suggest-radius")
    val background by animateColorAsState(
        if (selected) palette.container else MaterialTheme.colorScheme.surfaceContainer,
        label = "suggest-bg",
    )
    Surface(
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(radius),
        color = background,
        // On the pastel fill use the category's own dark text, so it stays readable in dark theme.
        contentColor = if (selected) palette.onContainer else MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(2.dp, if (selected) palette.accent else Color.Transparent),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ScallopBadge(spec = palette.shape, color = palette.accent) {
                Icon(
                    CategoryIcons.forKey(suggestion.category.iconKey),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(suggestion.category.name, style = MaterialTheme.typography.headlineSmall.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize))
                Text(suggestion.label, style = MaterialTheme.typography.labelMedium, color = palette.onContainer)
                Text(
                    suggestion.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) palette.onContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (selected) {
                Box(Modifier.size(24.dp).background(palette.accent, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(StashIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            } else {
                Box(Modifier.size(24.dp).border(2.dp, MaterialTheme.colorScheme.outline, CircleShape))
            }
        }
    }
}
