package io.github.tanmayvaity.stash.feature.settings.presentation

import io.github.tanmayvaity.stash.core.presentation.designsystem.component.InfoRow
import io.github.tanmayvaity.stash.core.presentation.platform.ExternalActions
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.LargeScreenHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.NavigationRow
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.PillButton
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SectionHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SwitchRow
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.ai.domain.AiAvailability
import io.github.tanmayvaity.stash.feature.ai.presentation.OnDeviceAiUiState
import io.github.tanmayvaity.stash.feature.ai.presentation.OnDeviceAiViewModel
import io.github.tanmayvaity.stash.feature.backup.domain.model.ExportFormat
import io.github.tanmayvaity.stash.feature.backup.domain.model.ImportSortState
import io.github.tanmayvaity.stash.feature.backup.presentation.BackupViewModel
import io.github.tanmayvaity.stash.feature.backup.presentation.CreateTypedDocument
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.StashActionSheet
import io.github.tanmayvaity.stash.feature.backup.presentation.component.ExportFormatSheet
import io.github.tanmayvaity.stash.feature.backup.presentation.component.ImportFormatSheet
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.isOn
import io.github.tanmayvaity.stash.feature.settings.presentation.component.AppearancePicker
import io.github.tanmayvaity.stash.feature.settings.presentation.component.CopyFormatPicker
import io.github.tanmayvaity.stash.feature.settings.presentation.component.OpenLinksInPicker
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode

@Composable
fun SettingsRoute(
    onOpenCategories: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: SettingsViewModel = hiltViewModel(),
    backupViewModel: BackupViewModel = hiltViewModel(),
    aiViewModel: OnDeviceAiViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ai by aiViewModel.uiState.collectAsStateWithLifecycle()
    val backupBusy by backupViewModel.busy.collectAsStateWithLifecycle()
    val importSorting by backupViewModel.sorting.collectAsStateWithLifecycle()
    val snackbars = LocalSnackbarHostState.current
    LaunchedEffect(backupViewModel) {
        backupViewModel.messages.collect { snackbars.showSnackbar(it) }
    }
    var exportFormat by rememberSaveable { mutableStateOf<ExportFormat?>(null) }
    var pickFormat by rememberSaveable { mutableStateOf(false) }
    val exportLauncher = rememberLauncherForActivityResult(CreateTypedDocument()) { uri ->
        val format = exportFormat
        if (uri != null && format != null) backupViewModel.onExport(format, uri.toString())
        exportFormat = null
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) backupViewModel.onImport(uri.toString())
    }
    var showImportSheet by rememberSaveable { mutableStateOf(false) }
    if (showImportSheet) {
        ImportFormatSheet(
            onChooseFile = {
                showImportSheet = false
                importLauncher.launch(importMimeTypes)
            },
            onDismiss = { showImportSheet = false },
        )
    }
    if (pickFormat) {
        ExportFormatSheet(
            linkCount = state.linkCount,
            onPick = { format ->
                pickFormat = false
                exportFormat = format
                exportLauncher.launch(format.mimeType to backupViewModel.fileName(format))
            },
            onDismiss = { pickFormat = false },
        )
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.Message -> snackbars.showSnackbar(effect.text)
            }
        }
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    SettingsScreen(
        state = state,
        actions = SettingsActions(
            onOpenCategories = onOpenCategories,
            onToggle = viewModel::onToggle,
            onCopyFormat = viewModel::onCopyFormat,
            onOpenLinksIn = viewModel::onOpenLinksIn,
            onThemeMode = viewModel::onThemeMode,
            onColorStyle = viewModel::onColorStyle,
            onDeleteAllLinks = viewModel::onDeleteAllLinks,
            onUseOnDeviceAi = { on ->
                viewModel.onToggle(Toggle.UseOnDeviceAi, on)
                if (on && ai.availability == AiAvailability.Downloadable) aiViewModel.onDownload()
            },
            onExport = { pickFormat = true },
            onImport = { showImportSheet = true },
            onOpenUrl = { url ->
                if (!ExternalActions.openUrl(context, url)) scope.launch { snackbars.showSnackbar("No app can open this link") }
            },
        ),
        backupBusy = backupBusy,
        importSorting = importSorting,
        ai = ai,
        version = version,
        modifier = modifier,
        contentPadding = contentPadding,
    )
}

data class SettingsActions(
    val onOpenCategories: () -> Unit = {},
    val onToggle: (Toggle, Boolean) -> Unit = { _, _ -> },
    val onCopyFormat: (CopyFormat) -> Unit = {},
    val onOpenLinksIn: (OpenLinksIn) -> Unit = {},
    val onThemeMode: (ThemeMode) -> Unit = {},
    val onColorStyle: (ColorStyle) -> Unit = {},
    val onDeleteAllLinks: () -> Unit = {},
    val onUseOnDeviceAi: (Boolean) -> Unit = {},
    val onExport: () -> Unit = {},
    val onImport: () -> Unit = {},
    val onOpenUrl: (String) -> Unit = {},
)

private val importMimeTypes = arrayOf("text/html", "application/json", "text/csv", "text/comma-separated-values", "text/plain", "text/markdown", "text/x-markdown", "application/octet-stream")

/** What the Import row says while imported links are being sorted, or just after. */
internal fun ImportSortState.label(): String? = when (this) {
    ImportSortState.Idle -> null
    is ImportSortState.Running -> "Sorting imported links · $done of $total"
    is ImportSortState.Finished -> buildString {
        append(if (sorted == 1) "Sorted 1 link" else "Sorted $sorted links")
        if (leftUnsorted > 0) append(", $leftUnsorted left in Unsorted")
    }
}

private data class ToggleRow(val toggle: Toggle, val title: String, val subtitle: String)

private val autoSortRows = listOf(
    ToggleRow(Toggle.AutoSort, "Auto-sort new links", "Sort by site, title and page text"),
    ToggleRow(Toggle.SuggestCategory, "Suggest a category", "Pre-select the category auto-sort picks. You still confirm with Save."),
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
    backupBusy: Boolean = false,
    importSorting: ImportSortState = ImportSortState.Idle,
    ai: OnDeviceAiUiState = OnDeviceAiUiState(),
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
        LargeScreenHeader(title = "Settings")
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
            SectionHeader("Appearance", Modifier.padding(top = 0.dp))
            AppearancePicker(
                selected = settings.themeMode,
                onSelect = actions.onThemeMode,
                colorStyle = settings.colorStyle,
                onColorStyle = actions.onColorStyle,
                shape = groupedShape(0, 1),
            )

            SectionHeader("Auto-sort")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val count = autoSortRows.size + 2
                autoSortRows.forEachIndexed { i, row ->
                    SwitchRow(
                        title = row.title,
                        subtitle = row.subtitle,
                        checked = settings.isOn(row.toggle),
                        onCheckedChange = { actions.onToggle(row.toggle, it) },
                        shape = groupedShape(i, count),
                    )
                }
                SwitchRow(
                    title = "Use on-device AI",
                    subtitle = ai.subtitle(settings.useOnDeviceAi),
                    checked = ai.isOn(settings.useOnDeviceAi),
                    onCheckedChange = actions.onUseOnDeviceAi,
                    shape = groupedShape(autoSortRows.size, count),
                )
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

            // The only row here; hidden, with its section, until the WebView supports in-app pages.
            if (state.inAppBrowserSupported) {
                SectionHeader("Opening links")
                OpenLinksInPicker(
                    selected = settings.openLinksIn,
                    onSelect = actions.onOpenLinksIn,
                    shape = groupedShape(0, 1),
                )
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

            SectionHeader("Your data")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                NavigationRow(
                    title = "Export links",
                    value = if (backupBusy) "Working…" else "JSON, CSV, HTML or Markdown",
                    onClick = { if (!backupBusy) actions.onExport() },
                    shape = groupedShape(0, 2),
                )
                NavigationRow(
                    title = "Import links",
                    value = importSorting.label() ?: "JSON, CSV, HTML, Markdown or text",
                    onClick = { if (!backupBusy) actions.onImport() },
                    shape = groupedShape(1, 2),
                )
            }
            Text(
                "Everything stays on this phone. Exports are plain files you can keep anywhere.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            PillButton(
                text = "Delete all links",
                onClick = { confirmDelete = true },
                enabled = state.linkCount > 0,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            )

            SectionHeader("About")
            val aboutCount = if (version != null) 4 else 3
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                NavigationRow(
                    title = "Source code",
                    value = "View Stash on GitHub",
                    onClick = { actions.onOpenUrl(AboutLinks.SOURCE_CODE) },
                    shape = groupedShape(0, aboutCount),
                )
                NavigationRow(
                    title = "Developer",
                    value = "Tanmay Vaity on GitHub",
                    onClick = { actions.onOpenUrl(AboutLinks.DEVELOPER) },
                    shape = groupedShape(1, aboutCount),
                )
                NavigationRow(
                    title = "Report a problem",
                    value = "Open an issue on GitHub",
                    onClick = { actions.onOpenUrl(AboutLinks.REPORT_PROBLEM) },
                    shape = groupedShape(2, aboutCount),
                )
                if (version != null) {
                    InfoRow(title = "Version", value = "Stash $version", shape = groupedShape(3, aboutCount))
                }
            }
        }
    }

    if (confirmDelete) {
        StashActionSheet(
            title = "Delete all links?",
            supportingText = "This removes ${if (state.linkCount == 1) "your 1 saved link" else "all ${state.linkCount} saved links"}. " +
                "Categories and site rules stay. This can't be undone.",
            onDismiss = { confirmDelete = false },
            confirmLabel = "Delete all",
            onConfirm = { confirmDelete = false; actions.onDeleteAllLinks() },
            destructive = true,
        )
    }
}
