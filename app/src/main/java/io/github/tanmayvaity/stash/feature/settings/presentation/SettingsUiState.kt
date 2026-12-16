package io.github.tanmayvaity.stash.feature.settings.presentation

import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val categoryCount: Int = 0,
    val ruleCount: Int = 0,
    val linkCount: Int = 0,
    /** Whether this phone's WebView can show pages in Stash; the Open links in row shows only then. */
    val inAppBrowserSupported: Boolean = false,
) {
    val categoriesValue: String
        get() = "$categoryCount · ${if (ruleCount == 1) "1 rule" else "$ruleCount rules"}"

    /** Example of what Copy link puts on the clipboard with the current settings. */
    val copySample: String
        get() {
            val url = "https://arxiv.org/abs/1706.03762"
            val title = "Attention Is All You Need"
            val main = when (settings.copyFormat) {
                CopyFormat.Url -> url
                CopyFormat.Markdown -> "[$title]($url)"
                CopyFormat.TitleAndUrl -> "$title — $url"
            }
            return if (settings.includeCategory) "$main\nSaved in AI" else main
        }
}

sealed interface SettingsEffect {
    data class Message(val text: String) : SettingsEffect
}
