package com.picmorrow.feature.home.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.picmorrow.feature.home.data.local.AiIntroPreferencesDataSource
import com.picmorrow.feature.settings.data.InMemoryPreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AiIntroPreferencesDataSourceTest {
    private val seenKey = booleanPreferencesKey("ai_intro_seen")

    @Test
    fun introIsUnseenWhenNothingIsStored() = runTest {
        assertFalse(AiIntroPreferencesDataSource(InMemoryPreferencesDataStore()).introSeen.first())
    }

    @Test
    fun introReadsStoredFlag() = runTest {
        val dataStore = InMemoryPreferencesDataStore(mutablePreferencesOf(seenKey to true))

        assertTrue(AiIntroPreferencesDataSource(dataStore).introSeen.first())
    }

    @Test
    fun markIntroSeenStoresTheFlag() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        val dataSource = AiIntroPreferencesDataSource(dataStore)

        dataSource.markIntroSeen()

        assertEquals(true, dataStore.current[seenKey])
        assertTrue(dataSource.introSeen.first())
    }
}
