package io.github.tanmayvaity.stash.feature.save.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryEditorSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryTag
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.PillButton
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SmallScreenHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashFilterChip
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.CategoryPalette
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.colors
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.feature.save.presentation.component.LinkField
import io.github.tanmayvaity.stash.feature.save.presentation.component.PreviewCard
import io.github.tanmayvaity.stash.feature.save.presentation.component.SuggestedCategoryCard
import kotlinx.coroutines.launch

@Composable
fun SaveRoute(
    initialUrl: String?,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: SaveViewModel = hiltViewModel<SaveViewModel, SaveViewModel.Factory>(
        creationCallback = { factory -> factory.create(initialUrl) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val snackbars = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SaveEffect.Saved -> {
                    onDone()
                    snackbars.showSnackbar(effect.message)
                }
                is SaveEffect.Message -> snackbars.showSnackbar(effect.text)
            }
        }
    }

    SaveScreen(
        state = state,
        onBack = onDone,
        onInputChange = viewModel::onInputChange,
        onPaste = {
            scope.launch {
                val text = clipboard.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
                viewModel.onPaste(text)
            }
        },
        onCategorySelected = viewModel::onCategorySelected,
        onCreateCategory = { name, color, argb -> viewModel.onCreateCategory(name, color, argb) },
        onRemoveTag = viewModel::onRemoveTag,
        onSave = viewModel::onSave,
        modifier = modifier,
        contentPadding = contentPadding,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SaveScreen(
    state: SaveUiState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onPaste: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onCreateCategory: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit,
    onRemoveTag: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var creatingCategory by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize().padding(contentPadding).imePadding()) {
        SmallScreenHeader("Save a link", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            LinkField(
                value = state.input,
                onValueChange = onInputChange,
                onPaste = onPaste,
                status = state.statusText,
                statusIsError = state.status == LookupStatus.Invalid || state.duplicateOf != null,
                statusIsSuccess = state.status == LookupStatus.Ready && state.duplicateOf == null,
            )

            state.preview?.let { PreviewCard(it, state.selectedCategory.colors) }

            if (state.status == LookupStatus.Ready) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.padding(start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Category", style = MaterialTheme.typography.titleSmall)
                        if (state.suggestion != null && !state.suggestion.fromSiteRule) {
                            CategoryTag(name = "Auto-sorted", colors = CategoryPalette.Neutral.copy(
                                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                                onContainer = MaterialTheme.colorScheme.onSurface,
                                accent = MaterialTheme.colorScheme.onSurface,
                            ))
                        }
                    }
                    state.suggestion?.let { suggestion ->
                        SuggestedCategoryCard(
                            suggestion = suggestion,
                            selected = state.suggestedSelected,
                            onClick = { onCategorySelected(suggestion.category.id) },
                        )
                    }
                    Text(
                        if (state.suggestion != null) "Or move it to" else "Nothing matched. Pick a category, or leave it Unsorted.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.otherCategories.forEach { category ->
                            val palette = category.colors
                            StashFilterChip(
                                label = category.name,
                                selected = category.id == state.selectedCategoryId,
                                onClick = { onCategorySelected(category.id) },
                                selectedContainer = palette.container,
                                selectedContent = palette.onContainer,
                                dot = palette.accent,
                            )
                        }
                        StashFilterChip(
                            label = "New",
                            selected = false,
                            onClick = { creatingCategory = true },
                            leading = { Icon(StashIcons.Plus, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        )
                    }
                }

                if (state.tags.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Suggested tags", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(start = 4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.tags.forEach { tag -> TagChip(tag, onRemove = { onRemoveTag(tag) }) }
                        }
                    }
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.background) {
            PillButton(
                text = state.saveLabel,
                onClick = onSave,
                icon = StashIcons.Bookmark,
                enabled = state.canSave,
                containerColor = if (state.canSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = if (state.canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
            )
        }
    }

    if (creatingCategory) {
        CategoryEditorSheet(
            title = "New category",
            confirmLabel = "Create",
            initialColorIndex = state.categories.size,
            onConfirm = { name, color, argb ->
                creatingCategory = false
                onCreateCategory(name, color, argb)
            },
            onDismiss = { creatingCategory = false },
        )
    }
}

@Composable
private fun TagChip(tag: String, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.height(36.dp),
    ) {
        Row(Modifier.padding(start = 12.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("#$tag", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Icon(StashIcons.Close, contentDescription = "Remove tag $tag", modifier = Modifier.size(16.dp))
            }
        }
    }
}
