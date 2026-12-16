package io.github.tanmayvaity.stash.feature.settings.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.tanmayvaity.stash.core.domain.model.CopyFormat
import io.github.tanmayvaity.stash.feature.settings.domain.ColorStyle
import io.github.tanmayvaity.stash.feature.settings.domain.ThemeMode
import io.github.tanmayvaity.stash.feature.settings.domain.Toggle
import io.github.tanmayvaity.stash.feature.settings.domain.UserSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun `defaults then persists changes`() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val store = PreferenceDataStoreFactory.create(scope = scope.backgroundScope) {
            folder.newFile("settings.preferences_pb").also { it.delete() }
        }
        val repo = DataStoreSettingsRepository(store)

        assertEquals(UserSettings(), repo.settings.first())

        repo.setToggle(Toggle.AutoSort, false)
        repo.setToggle(Toggle.IncludeCategory, true)
        repo.setCopyFormat(CopyFormat.Markdown)
        repo.setThemeMode(ThemeMode.Dark)
        repo.setColorStyle(ColorStyle.Wallpaper)

        val saved = repo.settings.first()
        assertEquals(false, saved.autoSort)
        assertEquals(true, saved.includeCategory)
        assertEquals(CopyFormat.Markdown, saved.copyFormat)
        assertEquals(true, saved.fetchPreviews)
        assertEquals(ThemeMode.Dark, saved.themeMode)
        assertEquals(ColorStyle.Wallpaper, saved.colorStyle)

        repo.setColorStyle(ColorStyle.Gruvbox)
        assertEquals(ColorStyle.Gruvbox, repo.settings.first().colorStyle)
    }
}
