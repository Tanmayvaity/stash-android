package io.github.tanmayvaity.stash.feature.quicksave.presentation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryEditorSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryChooser
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryTag
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.PillButton
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.ScallopBadge
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.ScallopSpec
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.UNSORTED_LABEL
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.domain.model.Category
import io.github.tanmayvaity.stash.feature.links.presentation.LinkItemUi
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkPreviewRow

/** Contents of the quick-save bottom sheet shown over the app the link was shared from. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickSaveSheetContent(
    state: QuickSaveUiState,
    sourceLabel: String,
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    onOpenStash: () -> Unit,
    onToggleChange: () -> Unit,
    onCategoryPicked: (Long) -> Unit,
    onCreateCategory: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit = { _, _, _ -> },
) {
    var creatingCategory by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
    // Everything above the buttons scrolls, so a long category list never squeezes them.
    Column(
        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ScallopBadge(spec = ScallopSpec.Cookie, color = MaterialTheme.colorScheme.primary) {
                Icon(StashIcons.Link, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(state.heading, style = MaterialTheme.typography.headlineSmall)
                Text(sourceLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onClose) {
                Icon(StashIcons.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (state.url.isNotEmpty()) {
            LinkPreviewRow(
                LinkItemUi(
                    id = 0,
                    title = state.title,
                    url = state.url.removePrefix("https://").removePrefix("http://"),
                    domain = state.domain,
                    time = "",
                    category = (state.stage as? QuickSaveStage.Ready)?.category,
                    autoSorted = false,
                ),
            )
        }

        when (val stage = state.stage) {
            QuickSaveStage.Sorting -> SortingRow()
            QuickSaveStage.NoLink -> Text(
                "There's no web link in what was shared.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            is QuickSaveStage.Ready -> {
                Row(
                    Modifier.heightIn(min = 48.dp).padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Label and tag wrap onto two lines when needed; the button keeps its word whole.
                    FlowRow(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when {
                                stage.alreadySaved -> "Saved in"
                                stage.category == null -> "Goes to"
                                else -> "Goes into"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        CategoryTag(
                            name = stage.category?.name ?: UNSORTED_LABEL,
                            colors = stage.category.colors,
                            autoSorted = stage.autoSorted && stage.category != null,
                            height = 32.dp,
                        )
                    }
                    TextButton(
                        onClick = onToggleChange,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text(
                            if (state.changing) "Cancel" else "Change",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                if (state.changing) {
                    CategoryChooser(
                        categories = state.categories,
                        selectedId = stage.category?.id,
                        onPick = onCategoryPicked,
                        onNewCategory = { creatingCategory = true },
                    )
                }
            }
        }

    }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(
                text = "Open Stash",
                onClick = onOpenStash,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            PillButton(text = state.confirmLabel, onClick = onConfirm, modifier = Modifier.weight(1f))
        }
    }

    if (creatingCategory) {
        CategoryEditorSheet(
            title = "New category",
            confirmLabel = "Create",
            initialColorIndex = state.categories.count { !it.isUnsorted },
            onConfirm = { name, color, argb ->
                creatingCategory = false
                onCreateCategory(name, color, argb)
            },
            onDismiss = { creatingCategory = false },
        )
    }
}

/** Expressive loading row: a scalloped shape that spins and breathes while sorting. */
@Composable
private fun SortingRow() {
    val transition = rememberInfiniteTransition(label = "sorting")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))),
        label = "rotation",
    )
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1100
                0.78f at 550 using LinearEasing
            },
            RepeatMode.Restart,
        ),
        label = "scale",
    )
    Row(
        Modifier
            .heightIn(min = 48.dp)
            .padding(horizontal = 4.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(48.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            ScallopBadge(
                spec = ScallopSpec.Sunny,
                color = MaterialTheme.colorScheme.primary,
                size = 34.dp,
                modifier = Modifier.rotate(rotation).scale(scale),
            ) {}
        }
        Text("Finding the right category…", style = MaterialTheme.typography.bodyLarge)
    }
}
