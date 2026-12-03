package com.picmorrow.feature.settings.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemePreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) {
    val themeMode: Flow<AppThemeMode> =
        dataStore.data.map { preferences ->
            AppThemeMode.fromStorageKey(preferences[ThemeModeKey])
        }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        dataStore.edit { preferences ->
            preferences[ThemeModeKey] = themeMode.storageKey
        }
    }

    private companion object {
        val ThemeModeKey = stringPreferencesKey("theme_mode")
    }
}
