package com.picmorrow.feature.appupdate.domain

import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText

/**
 * The installed build and which remote settings hold its platform's minimum version and store link.
 * [versionCode] is Android's versionCode or iOS's CFBundleVersion.
 */
data class InstalledAppInfo(
    val versionCode: Int,
    val minSupportedVersionCode: RemoteNumber,
    val storeUrl: RemoteText,
) {
    companion object {
        fun android(versionCode: Int) = InstalledAppInfo(
            versionCode = versionCode,
            minSupportedVersionCode = RemoteNumber.MinSupportedVersionCodeAndroid,
            storeUrl = RemoteText.StoreUrlAndroid,
        )

        fun ios(versionCode: Int) = InstalledAppInfo(
            versionCode = versionCode,
            minSupportedVersionCode = RemoteNumber.MinSupportedVersionCodeIos,
            storeUrl = RemoteText.StoreUrlIos,
        )
    }
}
