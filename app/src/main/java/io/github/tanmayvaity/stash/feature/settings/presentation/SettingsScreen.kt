package io.github.tanmayvaity.stash.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.designsystem.component.LargeScreenHeader
import io.github.tanmayvaity.stash.core.designsystem.component.NavigationRow
import io.github.tanmayvaity.stash.core.designsystem.component.PillButton
import io.github.tanmayvaity.stash.core.designsystem.component.SectionHeader
import io.github.tanmayvaity.stash.core.designsystem.component.SwitchRow
import io.github.tanmayvaity.stash.core.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.core.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.core.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.isOn
import io.github.tanmayvaity.stash.feature.settings.presentation.component.CopyFormatPicker

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenCategories: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbars = LocalSnackbarHostState.current
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.Message -> snackbars.showSnackbar(effect.text)
            }
        }
    }
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    SettingsScreen(
        state = state,
        actions = SettingsActions(
            onBack = onBack,
            onOpenCategories = onOpenCategories,
            onToggle = viewModel::onToggle,
            onCopyFormat = viewModel::onCopyFormat,
            onDeleteAllLinks = viewModel::onDeleteAllLinks,
        ),
        version = version,
        modifier = modifier,
        contentPadding = contentPadding,
    )
}

data class SettingsActions(
    val onBack: () -> Unit = {},
    val onOpenCategories: () -> Unit = {},
    val onToggle: (Toggle, Boolean) -> Unit = { _, _ -> },
    val onCopyFormat: (CopyFormat) -> Unit = {},
    val onDeleteAllLinks: () -> Unit = {},
)

private data class ToggleRow(val toggle: Toggle, val title: String, val subtitle: String)

private val autoSortRows = listOf(
    ToggleRow(Toggle.AutoSort, "Auto-sort new links", "Sort by site, title and page text"),
    ToggleRow(Toggle.AskBeforeSorting, "Ask before sorting", "Confirm the category each time you share to Stash"),
)

private val savingRows = listOf(
    ToggleRow(Toggle.OfferClipboardLinks, "Offer to save copied links", "When you open Stash with a link copied"),
    ToggleRow(Toggle.FetchPreviews, "Fetch link previews", "Title, description and reading time"),
    ToggleRow(Toggle.RemoveTracking, "Remove tracking tags", "Strip utm_ and similar from URLs"),
    ToggleRow(Toggle.WarnDuplicates, "Warn about duplicates", "Tell me if a link is already saved"),
)

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
    version: String? = null,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val settings = state.settings

    Column(
        modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState()),
    ) {
        LargeScreenHeader(title = "Settings", onBack = actions.onBack)
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
            SectionHeader("Auto-sort", Modifier.padding(top = 0.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val count = autoSortRows.size + 1
                autoSortRows.forEachIndexed { i, row ->
                    SwitchRow(
                        title = row.title,
                        subtitle = row.subtitle,
                        checked = settings.isOn(row.toggle),
                        onCheckedChange = { actions.onToggle(row.toggle, it) },
                        shape = groupedShape(i, count),
                    )
                }
                NavigationRow(
                    title = "Categories and site rules",
                    value = state.categoriesValue,
                    onClick = actions.onOpenCategories,
                    shape = groupedShape(count - 1, count),
                )
            }

            SectionHeader("Saving")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                savingRows.forEachIndexed { i, row ->
                    SwitchRow(
                        title = row.title,
                        subtitle = row.subtitle,
                        checked = settings.isOn(row.toggle),
                        onCheckedChange = { actions.onToggle(row.toggle, it) },
                        shape = groupedShape(i, savingRows.size),
                    )
                }
            }

            SectionHeader("Copy and share")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                CopyFormatPicker(
                    selected = settings.copyFormat,
                    sample = state.copySample,
                    onSelect = actions.onCopyFormat,
                    shape = groupedShape(0, 2),
                )
                SwitchRow(
                    title = "Include the category",
                    subtitle = "Adds “Saved in AI” under the link",
                    checked = settings.includeCategory,
                    onCheckedChange = { actions.onToggle(Toggle.IncludeCategory, it) },
                    shape = groupedShape(1, 2),
                )
            }

            PillButton(
                text = "Delete all links",
                onClick = { confirmDelete = true },
                enabled = state.linkCount > 0,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            )
            if (version != null) {
                Text(
                    "Stash $version",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete all links?") },
            text = {
                Text(
                    "This removes ${if (state.linkCount == 1) "your 1 saved link" else "all ${state.linkCount} saved links"}. " +
                        "Categories and site rules stay. This can't be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; actions.onDeleteAllLinks() }) {
                    Text("Delete all", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
}
