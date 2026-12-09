package com.picmorrow.feature.settings.domain.repository

import com.picmorrow.feature.settings.domain.model.DataSharing
import kotlinx.coroutines.flow.Flow

/** The user's saved choice about sharing usage data and crash reports. */
interface DataSharingRepository {
    val dataSharing: Flow<DataSharing>

    suspend fun setUsageData(enabled: Boolean)

    suspend fun setCrashReports(enabled: Boolean)
}
