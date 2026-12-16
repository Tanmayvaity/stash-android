package io.github.tanmayvaity.stash.feature.settings.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn

private val OpenLinksIn.label: String
    get() = when (this) {
        OpenLinksIn.InAppBrowser -> "In-app browser"
        OpenLinksIn.DefaultApp -> "Default app"
    }

/** Where tapped links open. [inAppSupported] false adds a note that in-app can't work here. */
@Composable
fun OpenLinksInPicker(
    selected: OpenLinksIn,
    inAppSupported: Boolean,
    onSelect: (OpenLinksIn) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceContainer, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Open links in", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(
                when {
                    !inAppSupported -> "This phone's WebView can't show pages inside Stash yet, so links open in your browser. Updating Android System WebView may add it."
                    selected == OpenLinksIn.InAppBrowser -> "Pages open inside Stash. Use the menu to switch to your browser."
                    else -> "Your browser, or the app that handles the link"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        ConnectedChoices(listOf(OpenLinksIn.InAppBrowser, OpenLinksIn.DefaultApp), selected, { it.label }, onSelect)
    }
}
