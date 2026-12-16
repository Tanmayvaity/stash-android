package io.github.tanmayvaity.stash.core.presentation.designsystem.util

import android.content.ClipData
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.toClipEntry

/** Copies plain [text] to the clipboard. */
suspend fun Clipboard.copyText(text: String, label: String = "Link") {
    setClipEntry(ClipData.newPlainText(label, text).toClipEntry())
}
