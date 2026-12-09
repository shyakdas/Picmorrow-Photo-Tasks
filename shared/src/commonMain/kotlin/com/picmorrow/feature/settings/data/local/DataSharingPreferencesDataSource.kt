package com.picmorrow.feature.settings.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.picmorrow.feature.settings.domain.model.DataSharing
import com.picmorrow.feature.settings.domain.repository.DataSharingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps the data sharing choice in the app's settings DataStore. Missing keys mean "on". */
class DataSharingPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : DataSharingRepository {
    override val dataSharing: Flow<DataSharing> =
        dataStore.data.map { preferences ->
            DataSharing(
                usageData = preferences[UsageDataKey] ?: true,
                crashReports = preferences[CrashReportsKey] ?: true,
            )
        }

    override suspend fun setUsageData(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[UsageDataKey] = enabled }
    }

    override suspend fun setCrashReports(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[CrashReportsKey] = enabled }
    }

    private companion object {
        val UsageDataKey = booleanPreferencesKey("usage_data_enabled")
        val CrashReportsKey = booleanPreferencesKey("crash_reports_enabled")
    }
}
