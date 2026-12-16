package io.github.tanmayvaity.stash.feature.settings.presentation

import io.github.tanmayvaity.stash.feature.browser.domain.usecase.IsInAppBrowserSupportedUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.OpenLinksIn
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.SetOpenLinksInUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.categories.domain.CategoryRepository
import io.github.tanmayvaity.stash.feature.categories.domain.SiteRuleRepository
import io.github.tanmayvaity.stash.feature.links.domain.LinkRepository
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.SettingsRepository
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.DeleteAllLinksUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    categoryRepository: CategoryRepository,
    siteRuleRepository: SiteRuleRepository,
    linkRepository: LinkRepository,
    private val deleteAllLinks: DeleteAllLinksUseCase,
    private val setOpenLinksIn: SetOpenLinksInUseCase,
    isInAppBrowserSupported: IsInAppBrowserSupportedUseCase,
) : ViewModel() {

    private val inAppSupported = isInAppBrowserSupported()

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        categoryRepository.observeCategories(),
        siteRuleRepository.observeRules(),
        linkRepository.observeLinkCount(),
    ) { settings, categories, rules, links ->
        // Unsupported: the row is hidden and counts as Default app; the stored choice is kept.
        val shown = if (inAppSupported) settings else settings.copy(openLinksIn = OpenLinksIn.DefaultApp)
        SettingsUiState(shown, categories.size, rules.size, links, inAppSupported)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(inAppBrowserSupported = inAppSupported))

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    fun onToggle(toggle: Toggle, on: Boolean) {
        viewModelScope.launch { settingsRepository.setToggle(toggle, on) }
    }

    fun onCopyFormat(format: CopyFormat) {
        viewModelScope.launch { settingsRepository.setCopyFormat(format) }
    }

    fun onOpenLinksIn(where: OpenLinksIn) {
        viewModelScope.launch { setOpenLinksIn(where) }
    }

    fun onThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onColorStyle(style: ColorStyle) {
        viewModelScope.launch { settingsRepository.setColorStyle(style) }
    }

    fun onDeleteAllLinks() {
        viewModelScope.launch {
            val count = uiState.value.linkCount
            deleteAllLinks()
            _effects.send(SettingsEffect.Message(if (count == 1) "Deleted 1 link" else "Deleted $count links"))
        }
    }
}
