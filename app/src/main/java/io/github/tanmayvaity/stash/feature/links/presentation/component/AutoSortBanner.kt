package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.ScallopSpec

/** Black banner telling the user auto-sort is on, with a shortcut to manage categories. */
@Composable
fun AutoSortBanner(onManage: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.primary,
        contentColor = colors.onPrimary,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 14.dp, end = 6.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ScallopBadge(spec = ScallopSpec.Sunny, color = colors.onPrimary) {
                Icon(StashIcons.AutoSort, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Auto-sort is on", style = MaterialTheme.typography.titleSmall)
                Text("New links sort themselves", style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(
                onClick = onManage,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.onPrimary),
            ) {
                Text("Manage", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
