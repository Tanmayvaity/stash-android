package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.component.OutlinedPillButton
import io.github.tanmayvaity.stash.core.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.designsystem.theme.ScallopSpec
import io.github.tanmayvaity.stash.core.designsystem.theme.colors
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi

/** Where a link can be sent from the share sheet. */
enum class ShareTarget { CopyLink, CopyMarkdown, Messages, MoreApps }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareLinkSheet(
    item: LinkItemUi,
    onTarget: (ShareTarget) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetHandle() },
    ) {
        ShareLinkSheetContent(item = item, onTarget = onTarget, onCancel = onDismiss)
    }
}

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

@Composable
fun ShareLinkSheetContent(
    item: LinkItemUi,
    onTarget: (ShareTarget) -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text("Share link", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 4.dp))
        LinkPreviewRow(item)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val c = MaterialTheme.colorScheme
            ShareTargetButton("Copy link", StashIcons.Copy, ScallopSpec.Cookie, c.primary, c.onPrimary) {
                onTarget(ShareTarget.CopyLink)
            }
            ShareTargetButton("Copy as Markdown", StashIcons.Markdown, ScallopSpec.Clover, Color(0xFFFFD8E4), Color(0xFF633B48)) {
                onTarget(ShareTarget.CopyMarkdown)
            }
            ShareTargetButton("Messages", StashIcons.Message, ScallopSpec.Sunny, Color(0xFFD3E3FD), Color(0xFF0842A0)) {
                onTarget(ShareTarget.Messages)
            }
            ShareTargetButton("More apps", StashIcons.More, ScallopSpec(12, 0.05f), c.surfaceContainerHighest, c.onSurfaceVariant) {
                onTarget(ShareTarget.MoreApps)
            }
        }
        OutlinedPillButton(text = "Cancel", onClick = onCancel, height = 48.dp, modifier = Modifier.fillMaxWidth())
    }
}

/** Badge, title and URL of the link being shared or saved. */
@Composable
fun LinkPreviewRow(item: LinkItemUi, modifier: Modifier = Modifier) {
    val colors = item.category.colors
    Row(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScallopBadge(spec = colors.shape, color = colors.container, size = 40.dp) {
            Text(item.letter, color = colors.onContainer, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                item.url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.ShareTargetButton(
    label: String,
    icon: ImageVector,
    shape: ScallopSpec,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, color = Color.Transparent, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ScallopBadge(spec = shape, color = container, size = 64.dp) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(24.dp))
            }
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
