package com.picmorrow.feature.settings.data

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.picmorrow.feature.settings.data.local.ThemePreferencesDataSource
import com.picmorrow.feature.settings.data.repository.ThemePreferenceRepositoryImpl
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemePreferencesDataSourceTest {
    private val themeModeKey = stringPreferencesKey("theme_mode")

    @Test
    fun themeModeDefaultsToSystemWhenNothingIsStored() = runTest {
        val dataSource = ThemePreferencesDataSource(InMemoryPreferencesDataStore())

        assertEquals(AppThemeMode.System, dataSource.themeMode.first())
    }

    @Test
    fun themeModeReadsStoredKey() = runTest {
        val dataStore = InMemoryPreferencesDataStore(mutablePreferencesOf(themeModeKey to "dark"))

        assertEquals(AppThemeMode.Dark, ThemePreferencesDataSource(dataStore).themeMode.first())
    }

    @Test
    fun unknownStoredKeyFallsBackToSystem() = runTest {
        val dataStore = InMemoryPreferencesDataStore(mutablePreferencesOf(themeModeKey to "sepia"))

        assertEquals(AppThemeMode.System, ThemePreferencesDataSource(dataStore).themeMode.first())
    }

    @Test
    fun setThemeModeWritesStorageKeyUnderThemeModePreference() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        val dataSource = ThemePreferencesDataSource(dataStore)

        dataSource.setThemeMode(AppThemeMode.Light)
        assertEquals("light", dataStore.current[themeModeKey])
        assertEquals(AppThemeMode.Light, dataSource.themeMode.first())

        dataSource.setThemeMode(AppThemeMode.Dark)
        assertEquals("dark", dataStore.current[themeModeKey])
        assertEquals(AppThemeMode.Dark, dataSource.themeMode.first())
    }

    @Test
    fun repositoryReadsAndWritesThroughDataSource() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        val repository = ThemePreferenceRepositoryImpl(ThemePreferencesDataSource(dataStore))

        assertEquals(AppThemeMode.System, repository.themeMode.first())

        repository.setThemeMode(AppThemeMode.Dark)

        assertEquals(AppThemeMode.Dark, repository.themeMode.first())
        assertEquals("dark", dataStore.current[themeModeKey])
    }
}
