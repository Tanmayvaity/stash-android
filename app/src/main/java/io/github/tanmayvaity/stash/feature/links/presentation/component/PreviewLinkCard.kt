package io.github.tanmayvaity.stash.feature.links.presentation.component

import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryTag
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryColors
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.UNSORTED_LABEL
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi

/** Pictures narrower than this are page icons, not cover images: shown small rather than stretched. */
private const val MIN_COVER_WIDTH_PX = 320
private const val COVER_WIDTH_PX = 960
private val BESIDE_BELOW_WIDTH = 340.dp
private const val BESIDE_FROM_FONT_SCALE = 1.5f

/**
 * A saved link with a picture of the page on top, then title, domain and time, category tag,
 * and copy/share. Without a picture (none, still loading, failed, or previews off) the top shows
 * the link's coloured letter badge instead. Long press and selection work as in [LinkCard].
 */
@Composable
fun PreviewLinkCard(
    item: LinkItemUi,
    shape: Shape,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    selected: Boolean = false,
    onLongClick: () -> Unit = {},
    onToggleSelected: () -> Unit = {},
) {
    val colors = item.category.colors
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = shape,
        color = if (selected) scheme.secondaryContainer else scheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        val clickable = Modifier
            .combinedClickable(
                onClick = if (selecting) onToggleSelected else onOpen,
                onLongClick = onLongClick,
                onLongClickLabel = "Select",
            )
            .semantics { if (selecting) this.selected = selected }
            .padding(8.dp)
        BoxWithConstraints {
            // On narrow screens or with large text a full-width picture would fill the screen:
            // put a square one beside the text instead.
            val beside = maxWidth < BESIDE_BELOW_WIDTH || LocalDensity.current.fontScale >= BESIDE_FROM_FONT_SCALE
            if (beside) {
                Row(clickable, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PictureBox(item, colors, selected, Modifier.size(96.dp))
                    Details(item, colors, selecting, onCopy, onShare, Modifier.weight(1f))
                }
            } else {
                Column(clickable) {
                    PictureBox(
                        item,
                        colors,
                        selected,
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f).heightIn(max = 220.dp),
                    )
                    Details(item, colors, selecting, onCopy, onShare, Modifier.padding(start = 8.dp, top = 10.dp))
                }
            }
        }
    }
}

@Composable
private fun PictureBox(item: LinkItemUi, colors: CategoryColors, selected: Boolean, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.clip(RoundedCornerShape(16.dp))) {
        PagePicture(item, colors)
        if (selected) {
            ScallopBadge(
                spec = colors.shape,
                color = scheme.primary,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                size = 40.dp,
            ) {
                Icon(StashIcons.Check, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun Details(
    item: LinkItemUi,
    colors: CategoryColors,
    selecting: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            item.title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${item.domain} · ${item.time}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                CategoryTag(
                    name = item.category?.name ?: UNSORTED_LABEL,
                    colors = colors,
                    autoSorted = item.autoSorted && item.category != null,
                )
            }
            if (!selecting) {
                ActionIcon(StashIcons.Copy, "Copy link", onCopy)
                ActionIcon(StashIcons.Share, "Share link", onShare)
            }
        }
    }
}

/** The page's picture, or the letter badge on the category colour while there isn't one. */
@Composable
private fun PagePicture(item: LinkItemUi, colors: CategoryColors) {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(color = colors.container, modifier = Modifier.fillMaxSize()) {}
        if (item.imageUrl == null) {
            LetterBadge(item, colors)
            return@Box
        }
        val painter = rememberAsyncImagePainter(
            ImageRequest.Builder(LocalContext.current)
                .data(item.imageUrl)
                // A fixed target so loading doesn't wait on layout; smaller pictures keep their size.
                .size(COVER_WIDTH_PX, COVER_WIDTH_PX * 9 / 16)
                .crossfade(true)
                .build(),
        )
        val state by painter.state.collectAsState()
        when (val s = state) {
            is AsyncImagePainter.State.Success ->
                if (s.result.image.width >= MIN_COVER_WIDTH_PX) {
                    Image(painter, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    // A page icon: show it whole, at icon size, on the category colour.
                    Image(
                        painter,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)),
                    )
                }
            else -> {
                LetterBadge(item, colors)
                // Keeps the painter loading; it draws nothing until it succeeds.
                Image(painter, contentDescription = null, modifier = Modifier.size(1.dp))
            }
        }
    }
}

@Composable
private fun LetterBadge(item: LinkItemUi, colors: CategoryColors) {
    ScallopBadge(spec = colors.shape, color = colors.accent, size = 56.dp) {
        Text(
            item.letter,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.requiredSize(48.dp)) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}
