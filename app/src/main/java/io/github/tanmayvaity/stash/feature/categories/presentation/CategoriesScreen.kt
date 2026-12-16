package io.github.tanmayvaity.stash.feature.categories.presentation

import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import kotlin.math.roundToInt
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.COLLAPSED_CATEGORY_COUNT
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategorySearchField
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.CategoryEditorSheet
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.LargeScreenHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.OutlinedPillButton
import io.github.tanmayvaity.stash.core.presentation.designsystem.component.SectionHeader
import io.github.tanmayvaity.stash.core.presentation.designsystem.icon.StashIcons
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.core.presentation.designsystem.util.LocalSnackbarHostState
import io.github.tanmayvaity.stash.feature.categories.presentation.component.AddSiteRuleSheet
import io.github.tanmayvaity.stash.feature.categories.presentation.component.AutoSortCard
import io.github.tanmayvaity.stash.feature.categories.presentation.component.CategoryActionsSheet
import io.github.tanmayvaity.stash.feature.categories.presentation.component.CategoryCard
import io.github.tanmayvaity.stash.feature.categories.presentation.component.DeleteCategorySheet
import io.github.tanmayvaity.stash.feature.categories.presentation.component.SiteRuleRow

@Composable
fun CategoriesRoute(
    onOpenCategory: (Long) -> Unit,
    modifier: Modifier = Modifier,
    scrollToSiteRules: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(),
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbars = LocalSnackbarHostState.current
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CategoriesEffect.Message -> snackbars.showSnackbar(effect.text)
                is CategoriesEffect.OpenCategory -> onOpenCategory(effect.id)
            }
        }
    }
    CategoriesScreen(
        state = state,
        actions = CategoriesActions(
            onShowLinks = viewModel::onShowLinks,
            onCreate = { name, color, argb -> viewModel.onCreate(name, color, argb) },
            onRename = { id, name, color, argb -> viewModel.onRename(id, name, color, argb) },
            onDelete = viewModel::onDelete,
            onAddRule = viewModel::onAddRule,
            onDeleteRule = viewModel::onDeleteRule,
            onAutoSortChange = viewModel::onAutoSortChange,
            onTogglePinned = viewModel::onTogglePinned,
        ),
        modifier = modifier,
        contentPadding = contentPadding,
        scrollToSiteRules = scrollToSiteRules,
    )
}

data class CategoriesActions(
    val onShowLinks: (Long) -> Unit = {},
    val onCreate: (name: String, colorIndex: Int, colorArgb: Int?) -> Unit = { _, _, _ -> },
    val onRename: (id: Long, name: String, colorIndex: Int, colorArgb: Int?) -> Unit = { _, _, _, _ -> },
    val onDelete: (Long) -> Unit = {},
    val onAddRule: (String, Long) -> Unit = { _, _ -> },
    val onDeleteRule: (Long) -> Unit = {},
    val onAutoSortChange: (Boolean) -> Unit = {},
    val onTogglePinned: (Long) -> Unit = {},
)


@Composable
fun CategoriesScreen(
    state: CategoriesUiState,
    actions: CategoriesActions,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    scrollToSiteRules: Boolean = false,
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    var viewportTop by remember { mutableFloatStateOf(0f) }
    var rulesTop by remember { mutableFloatStateOf(Float.NaN) }
    var scrolledToRules by rememberSaveable { mutableStateOf(false) }
    val highlight = remember { Animatable(0f) }
    // Opened from Settings: once the categories are laid out, glide down to the site rules and
    // flash their header so it's clear where to look.
    val loaded = state.categories.isNotEmpty()
    LaunchedEffect(scrollToSiteRules, loaded) {
        if (!scrollToSiteRules || scrolledToRules || !loaded) return@LaunchedEffect
        // Wait for the categories to be laid out, so the scroll range and positions are real.
        snapshotFlow { Triple(scroll.maxValue, rulesTop, viewportTop) }
            .first { (max, top, _) -> !top.isNaN() && (max > 0 || top - viewportTop < scroll.viewportSize) }
        scrolledToRules = true
        val target = (scroll.value + rulesTop - viewportTop).roundToInt().coerceIn(0, scroll.maxValue)
        scroll.animateScrollTo(target, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        highlight.snapTo(1f)
        highlight.animateTo(0f, tween(durationMillis = 1_400, delayMillis = 300))
    }
    var addingRule by rememberSaveable { mutableStateOf(false) }
    var ruleCategory by rememberSaveable { mutableStateOf<Long?>(null) }
    var actionsFor by rememberSaveable { mutableStateOf<Long?>(null) }
    var renaming by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(
        modifier
            .fillMaxSize()
            .padding(contentPadding)
            .onGloballyPositioned { viewportTop = it.positionInRoot().y }
            .verticalScroll(scroll),
    ) {
        LargeScreenHeader(title = "Categories", subtitle = state.summary)
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp)) {
            AutoSortCard(on = state.autoSort, onChange = actions.onAutoSortChange)

            SectionHeader("Your categories", Modifier.padding(bottom = 2.dp))
            // Search appears once the grid is long enough to need it.
            var query by rememberSaveable { mutableStateOf("") }
            val searchable = state.categories.size > COLLAPSED_CATEGORY_COUNT
            val shown = if (searchable) {
                state.categories.filter { it.category.name.contains(query.trim(), ignoreCase = true) }
            } else {
                state.categories
            }
            if (searchable) {
                CategorySearchField(query = query, onQueryChange = { query = it }, modifier = Modifier.padding(bottom = 10.dp))
            }
            if (searchable && shown.isEmpty()) {
                Text(
                    "No category called \u201c${query.trim()}\u201d",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { item ->
                            CategoryCard(
                                item,
                                onClick = { actions.onShowLinks(item.category.id) },
                                onLongClick = { actionsFor = item.category.id },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            if (state.categories.isNotEmpty()) {
                Text(
                    "Tap a category to see its links. Hold it for more options.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, top = 10.dp),
                )
            }
            OutlinedPillButton(
                text = "New category",
                icon = StashIcons.Plus,
                onClick = { creating = true },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .onGloballyPositioned { rulesTop = it.positionInRoot().y }
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = highlight.value),
                        RoundedCornerShape(16.dp),
                    )
                    .padding(start = 16.dp, top = 12.dp, bottom = 10.dp, end = 16.dp),
            ) {
                Text("Site rules", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(
                    "Links from these sites always skip auto-sorting.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val count = state.rules.size + 1
                state.rules.forEachIndexed { index, rule ->
                    SiteRuleRow(rule, shape = groupedShape(index, count), onRemove = { actions.onDeleteRule(rule.id) })
                }
                Surface(
                    onClick = { addingRule = true },
                    enabled = state.ruleCategories.isNotEmpty(),
                    shape = groupedShape(count - 1, count),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(StashIcons.Plus, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text("Add a site rule", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }

    val selected = state.categories.find { it.category.id == actionsFor }
    if (selected != null) {
        CategoryActionsSheet(
            item = selected,
            ruleCount = state.rules.count { it.category.id == selected.category.id },
            onShowLinks = { actionsFor = null; actions.onShowLinks(selected.category.id) },
            onRename = { actionsFor = null; renaming = selected.category.id },
            onAddRule = { actionsFor = null; ruleCategory = selected.category.id; addingRule = true },
            onTogglePinned = { actionsFor = null; actions.onTogglePinned(selected.category.id) },
            onDelete = { actionsFor = null; deleting = selected.category.id },
            onDismiss = { actionsFor = null },
        )
    }
    if (creating) {
        CategoryEditorSheet(
            title = "New category",
            confirmLabel = "Create",
            initialColorIndex = state.ownCategoryCount,
            onConfirm = { name, color, argb -> creating = false; actions.onCreate(name, color, argb) },
            onDismiss = { creating = false },
        )
    }
    state.categories.find { it.category.id == renaming && !it.category.isUnsorted }?.let { item ->
        CategoryEditorSheet(
            title = "Edit category",
            confirmLabel = "Save",
            initialName = item.category.name,
            initialColorIndex = item.category.colorIndex,
            initialColorArgb = item.category.colorArgb,
            iconKey = item.category.iconKey,
            onConfirm = { name, color, argb -> renaming = null; actions.onRename(item.category.id, name, color, argb) },
            onDismiss = { renaming = null },
        )
    }
    state.categories.find { it.category.id == deleting && !it.category.isUnsorted }?.let { item ->
        DeleteCategorySheet(
            name = item.category.name,
            linkCount = item.linkCount,
            onConfirm = { deleting = null; actions.onDelete(item.category.id) },
            onDismiss = { deleting = null },
        )
    }
    if (addingRule) {
        AddSiteRuleSheet(
            categories = state.ruleCategories,
            initialCategoryId = ruleCategory,
            onAdd = { site, id -> addingRule = false; ruleCategory = null; actions.onAddRule(site, id) },
            onDismiss = { addingRule = false; ruleCategory = null },
        )
    }
}
