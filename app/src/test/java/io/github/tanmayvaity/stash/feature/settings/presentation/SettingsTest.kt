package io.github.tanmayvaity.stash.feature.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import io.github.tanmayvaity.stash.core.presentation.designsystem.theme.StashTheme
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.DeleteAllLinksUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.usecase.ObserveAppearanceUseCase
import io.github.tanmayvaity.stash.feature.settings.domain.Appearance
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.testing.FakeCategoryRepository
import io.github.tanmayvaity.stash.testing.FakeLinkRepository
import io.github.tanmayvaity.stash.testing.FakeSettingsRepository
import io.github.tanmayvaity.stash.testing.FakeSiteRuleRepository
import io.github.tanmayvaity.stash.testing.MainDispatcherRule
import io.github.tanmayvaity.stash.testing.TestData.link
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class SettingsTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val mainRule = MainDispatcherRule()

    @Test
    fun copySampleFollowsFormatAndCategory() {
        assertEquals("https://arxiv.org/abs/1706.03762", SettingsUiState().copySample)
        assertEquals(
            "[Attention Is All You Need](https://arxiv.org/abs/1706.03762)\nSaved in AI",
            SettingsUiState(UserSettings(copyFormat = CopyFormat.Markdown, includeCategory = true)).copySample,
        )
    }

    @Test
    fun viewModelSavesTogglesAndDeletesLinks() = runTest {
        val settings = FakeSettingsRepository()
        val links = FakeLinkRepository(listOf(link(1), link(2)))
        val vm = SettingsViewModel(settings, FakeCategoryRepository(), FakeSiteRuleRepository(), links, DeleteAllLinksUseCase(links))

        vm.onToggle(Toggle.RemoveTracking, false)
        vm.onCopyFormat(CopyFormat.TitleAndUrl)
        vm.onThemeMode(ThemeMode.Dark)
        vm.onColorStyle(ColorStyle.Wallpaper)
        assertEquals(ColorStyle.Wallpaper, settings.state.value.colorStyle)
        assertEquals(ThemeMode.Dark, settings.state.value.themeMode)
        assertEquals(false, settings.state.value.removeTracking)
        assertEquals(CopyFormat.TitleAndUrl, settings.state.value.copyFormat)

        vm.uiState.test {
            assertEquals(2, expectMostRecentItem().linkCount)
            vm.effects.test {
                vm.onDeleteAllLinks()
                assertEquals(SettingsEffect.Message("Deleted 2 links"), awaitItem())
            }
            assertEquals(0, expectMostRecentItem().linkCount)
        }
    }

    @Test
    fun appearanceUseCaseEmitsOnlyChanges() = runTest {
        val settings = FakeSettingsRepository()
        ObserveAppearanceUseCase(settings)().test {
            assertEquals(Appearance(), awaitItem())
            settings.setToggle(Toggle.AutoSort, false)
            settings.setThemeMode(ThemeMode.Light)
            assertEquals(Appearance(ThemeMode.Light, ColorStyle.Stash), awaitItem())
            settings.setColorStyle(ColorStyle.Wallpaper)
            assertEquals(Appearance(ThemeMode.Light, ColorStyle.Wallpaper), awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun screenShowsSectionsAndForwardsActions() {
        var toggled: Pair<Toggle, Boolean>? = null
        var format: CopyFormat? = null
        var theme: ThemeMode? = null
        var style: ColorStyle? = null
        var exported = false
        var imported = false
        val opened = mutableListOf<String>()
        compose.setContent {
            StashTheme(darkTheme = false) {
                SettingsScreen(
                    state = SettingsUiState(categoryCount = 6, ruleCount = 3, linkCount = 8),
                    actions = SettingsActions(
                        onToggle = { t, on -> toggled = t to on },
                        onCopyFormat = { format = it },
                        onThemeMode = { theme = it },
                        onColorStyle = { style = it },
                        onExport = { exported = true },
                        onImport = { imported = true },
                        onOpenUrl = { opened += it },
                    ),
                    version = "1.0",
                )
            }
        }
        compose.onNodeWithText("Appearance").assertIsDisplayed()
        compose.onNodeWithText("Follows your phone's dark theme setting").assertIsDisplayed()
        compose.onNodeWithText("Dark").performClick()
        compose.onNodeWithText("Black and white").assertIsDisplayed()
        compose.onNodeWithText("Wallpaper").performClick()
        compose.onNodeWithText("Categories and site rules").assertIsDisplayed()
        compose.onNodeWithText("6 · 3 rules").assertIsDisplayed()
        compose.onNodeWithText("Use on-device AI").assertIsDisplayed()
        compose.onNodeWithText("Ask before sorting").performClick()
        compose.onNodeWithText("Markdown").performScrollTo().performClick()
        compose.onNodeWithText("Export links").performScrollTo().performClick()
        compose.onNodeWithText("Import links").performScrollTo().performClick()
        compose.onNodeWithText("Source code").performScrollTo().performClick()
        compose.onNodeWithText("Developer").performScrollTo().performClick()
        compose.onNodeWithText("Report a problem").performScrollTo().performClick()
        compose.onNodeWithText("Stash 1.0").performScrollTo().assertIsDisplayed()
        assertEquals(listOf(AboutLinks.SOURCE_CODE, AboutLinks.DEVELOPER, AboutLinks.REPORT_PROBLEM), opened)
        assertEquals(Toggle.AskBeforeSorting to true, toggled)
        assertEquals(CopyFormat.Markdown, format)
        assertEquals(ThemeMode.Dark, theme)
        assertEquals(ColorStyle.Wallpaper, style)
        assertEquals(true, exported)
        assertEquals(true, imported)
    }
}
