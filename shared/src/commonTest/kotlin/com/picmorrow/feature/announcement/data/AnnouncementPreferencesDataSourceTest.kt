package com.picmorrow.feature.announcement.data

import com.picmorrow.feature.settings.data.InMemoryPreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AnnouncementPreferencesDataSourceTest {
    @Test
    fun nothingIsDismissedAtFirst() = runTest {
        assertNull(AnnouncementPreferencesDataSource(InMemoryPreferencesDataStore()).dismissedId.first())
    }

    @Test
    fun remembersTheLastDismissedId() = runTest {
        val dataSource = AnnouncementPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.dismiss("outage-1")
        dataSource.dismiss("news-2")

        assertEquals("news-2", dataSource.dismissedId.first())
    }
}
