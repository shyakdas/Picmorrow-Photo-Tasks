package com.picmorrow.feature.home.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.picmorrow.feature.home.domain.repository.AiIntroRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps the "AI is on" introduction flag in the shared settings DataStore. */
class AiIntroPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : AiIntroRepository {
    override val introSeen: Flow<Boolean> =
        dataStore.data.map { preferences -> preferences[AiIntroSeenKey] ?: false }

    override suspend fun markIntroSeen() {
        dataStore.edit { preferences -> preferences[AiIntroSeenKey] = true }
    }

    private companion object {
        val AiIntroSeenKey = booleanPreferencesKey("ai_intro_seen")
    }
}
