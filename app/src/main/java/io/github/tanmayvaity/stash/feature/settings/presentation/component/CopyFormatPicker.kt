package io.github.tanmayvaity.stash.feature.settings.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

/** Copy format choice with a sample of what Copy link puts on the clipboard. */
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
        ConnectedChoices(CopyFormat.entries, selected, { it.label }, onSelect)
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
