package com.picmorrow.feature.settings.data

import com.picmorrow.feature.settings.data.local.DataSharingPreferencesDataSource
import com.picmorrow.feature.settings.domain.model.DataSharing
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DataSharingPreferencesDataSourceTest {
    @Test
    fun bothAreOnWhenNothingIsStored() = runTest {
        val dataSource = DataSharingPreferencesDataSource(InMemoryPreferencesDataStore())

        assertEquals(DataSharing(usageData = true, crashReports = true), dataSource.dataSharing.first())
    }

    @Test
    fun eachChoiceIsStoredOnItsOwn() = runTest {
        val dataSource = DataSharingPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.setUsageData(false)
        assertEquals(DataSharing(usageData = false, crashReports = true), dataSource.dataSharing.first())

        dataSource.setCrashReports(false)
        dataSource.setUsageData(true)
        assertEquals(DataSharing(usageData = true, crashReports = false), dataSource.dataSharing.first())
    }

    @Test
    fun crashReportsCanBeOffWhileUsageDataIsUnset() = runTest {
        val dataSource = DataSharingPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.setCrashReports(false)

        assertEquals(DataSharing(usageData = true, crashReports = false), dataSource.dataSharing.first())
    }
}
