package io.github.tanmayvaity.stash.feature.links.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.designsystem.component.StashExtendedFab
import io.github.tanmayvaity.stash.core.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.links.presentation.component.AutoSortBanner
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinkCard
import io.github.tanmayvaity.stash.feature.links.presentation.component.LinksSearchBar

/** Actions the links screen hands to the app (navigation and system integrations). */
data class LinksActions(
    val onSaveLink: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onManageCategories: () -> Unit = {},
    val onOpenLink: (LinkItemUi) -> Unit = {},
    val onCopyLink: (LinkItemUi) -> Unit = {},
    val onShareLink: (LinkItemUi) -> Unit = {},
)

@Composable
fun LinksRoute(
    actions: LinksActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: LinksViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LinksScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        actions = actions,
        contentPadding = contentPadding,
        modifier = modifier,
    )
}

@Composable
fun LinksScreen(
    state: LinksUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (Long?) -> Unit,
    actions: LinksActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    Box(modifier.fillMaxSize().padding(contentPadding)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item(key = "header") {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    LinksSearchBar(
                        query = state.query,
                        onQueryChange = onQueryChange,
                        onOpenSettings = actions.onOpenSettings,
                    )
                    Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 20.dp)) {
                        Text("Your links", style = MaterialTheme.typography.displaySmall)
                        Text(
                            state.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
            item(key = "chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                ) {
                    items(state.chips, key = { it.categoryId ?: -1L }) { chip ->
                        StashFilterChip(
                            label = chip.label,
                            selected = chip.selected,
                            onClick = { onFilterSelected(chip.categoryId) },
                        )
                    }
                }
            }
            if (state.autoSortEnabled) {
                item(key = "banner") {
                    AutoSortBanner(
                        onManage = actions.onManageCategories,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
            state.groups.forEach { group ->
                item(key = "group-${group.group}") {
                    Text(
                        group.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 8.dp),
                    )
                }
                itemsIndexed(group.links, key = { _, link -> link.id }) { index, link ->
                    LinkCard(
                        item = link,
                        shape = groupedShape(index, group.links.size),
                        onOpen = { actions.onOpenLink(link) },
                        onCopy = { actions.onCopyLink(link) },
                        onShare = { actions.onShareLink(link) },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 3.dp)
                            .animateItem(),
                    )
                }
            }
            if (state.isEmpty) {
                item(key = "empty") {
                    Text(
                        text = if (state.totalLinks == 0) {
                            "No links yet. Tap Save link, or share a link to Stash from any app."
                        } else {
                            "Nothing matches that. Try another search or category."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 36.dp, vertical = 48.dp),
                    )
                }
            }
        }
        StashExtendedFab(
            text = "Save link",
            icon = StashIcons.Plus,
            onClick = actions.onSaveLink,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        )
    }
}
