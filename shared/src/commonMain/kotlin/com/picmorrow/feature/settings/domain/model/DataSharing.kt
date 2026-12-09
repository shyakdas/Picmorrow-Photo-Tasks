package com.picmorrow.feature.settings.domain.model

/**
 * What the user lets Picmorrow send. [usageData] covers analytics events and performance traces;
 * [crashReports] covers Crashlytics crash and error reports. Both are on until the user turns them off.
 */
data class DataSharing(
    val usageData: Boolean = true,
    val crashReports: Boolean = true,
)
