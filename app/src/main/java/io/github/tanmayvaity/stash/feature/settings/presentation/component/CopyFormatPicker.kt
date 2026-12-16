package io.github.tanmayvaity.stash.feature.settings.presentation.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat

private val CopyFormat.label: String
    get() = when (this) {
        CopyFormat.Url -> "URL"
        CopyFormat.Markdown -> "Markdown"
        CopyFormat.TitleAndUrl -> "Title + URL"
    }

/**
 * Expressive connected button group: the selected option becomes a full pill, the others keep
 * rounded outer ends and tight inner corners.
 */
@Composable
fun CopyFormatPicker(
    selected: CopyFormat,
    sample: String,
    onSelect: (CopyFormat) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surfaceContainer, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Copy format", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            val options = CopyFormat.entries
            options.forEachIndexed { index, format ->
                val on = format == selected
                val outer = 24.dp
                val inner = 8.dp
                val start by animateDpAsState(if (on || index == 0) outer else inner, tween(300), label = "start")
                val end by animateDpAsState(if (on || index == options.lastIndex) outer else inner, tween(300), label = "end")
                Surface(
                    selected = on,
                    onClick = { onSelect(format) },
                    shape = RoundedCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end),
                    color = if (on) colors.primary else colors.surfaceContainerHighest,
                    contentColor = if (on) colors.onPrimary else colors.onSurface,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text(format.label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Text(
            sample,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.background, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}
