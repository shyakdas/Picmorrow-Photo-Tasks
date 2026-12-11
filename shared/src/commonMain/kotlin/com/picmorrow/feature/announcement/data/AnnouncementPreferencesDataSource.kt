package com.picmorrow.feature.announcement.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.picmorrow.feature.announcement.domain.DismissedAnnouncementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps the id of the last closed announcement in the shared settings DataStore. */
class AnnouncementPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : DismissedAnnouncementRepository {
    override val dismissedId: Flow<String?> =
        dataStore.data.map { preferences -> preferences[DismissedIdKey] }

    override suspend fun dismiss(id: String) {
        dataStore.edit { preferences -> preferences[DismissedIdKey] = id }
    }

    private companion object {
        val DismissedIdKey = stringPreferencesKey("announcement_dismissed_id")
    }
}
