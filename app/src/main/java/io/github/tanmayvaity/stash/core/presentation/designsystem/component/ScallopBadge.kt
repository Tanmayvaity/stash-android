package io.github.tanmayvaity.stash.core.presentation.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.ScallopShape
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.ScallopSpec

/** A scalloped badge filled with [color], holding a letter or an icon. */
@Composable
fun ScallopBadge(
    spec: ScallopSpec,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val shape = remember(spec) { ScallopShape(spec) }
    Box(
        modifier = modifier
            .size(size)
            .background(color, shape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
