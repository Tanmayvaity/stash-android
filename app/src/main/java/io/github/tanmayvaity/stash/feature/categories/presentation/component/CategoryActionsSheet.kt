package io.github.tanmayvaity.stash.feature.categories.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.designsystem.component.NavigationRow
import io.github.tanmayvaity.stash.core.designsystem.theme.groupedShape
import io.github.tanmayvaity.stash.feature.categories.domain.model.CategoryWithCount
import io.github.tanmayvaity.stash.feature.categories.presentation.countLabel
import io.github.tanmayvaity.stash.feature.links.presentation.component.SheetHandle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryActionsSheet(
    item: CategoryWithCount,
    onShowLinks: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetHandle() },
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.category.name, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 4.dp, bottom = 14.dp))
            NavigationRow("Show links", onShowLinks, groupedShape(0, 3), value = item.countLabel())
            NavigationRow("Rename", onRename, groupedShape(1, 3))
            NavigationRow("Delete", onDelete, groupedShape(2, 3))
        }
    }
}
