package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.feature.settings.domain.LinkLayout

val LinkLayout.label: String
    get() = when (this) {
        LinkLayout.Cards -> "Cards"
        LinkLayout.Compact -> "Compact"
        LinkLayout.Plain -> "Plain links"
        LinkLayout.Previews -> "Previews"
    }

val LinkLayout.icon: ImageVector
    get() = when (this) {
        LinkLayout.Cards -> StashIcons.ViewCards
        LinkLayout.Compact -> StashIcons.ViewList
        LinkLayout.Plain -> StashIcons.Link
        LinkLayout.Previews -> StashIcons.ViewImages
    }

/** The button next to "Your links": shows the current layout and opens a menu of all of them. */
@Composable
fun LinkLayoutMenu(
    current: LinkLayout,
    onChoose: (LinkLayout) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        FilledTonalIconButton(onClick = { open = true }) {
            Icon(current.icon, contentDescription = "Link layout: ${current.label}")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            LinkLayout.entries.forEach { layout ->
                DropdownMenuItem(
                    text = { Text(layout.label) },
                    leadingIcon = { Icon(layout.icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    trailingIcon = if (layout == current) {
                        { Icon(StashIcons.Check, contentDescription = "Selected", modifier = Modifier.size(20.dp)) }
                    } else {
                        null
                    },
                    onClick = {
                        open = false
                        onChoose(layout)
                    },
                )
            }
        }
    }
}
