package com.picmorrow.feature.appupdate.domain

import com.picmorrow.core.config.DefaultFeatureFlags
import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CheckForceUpdateUseCaseTest {
    @Test
    fun defaultSettingsNeverBlock() {
        val check = CheckForceUpdateUseCase(DefaultFeatureFlags, InstalledAppInfo.android(versionCode = 1))

        assertNull(check())
    }

    @Test
    fun buildAtTheMinimumIsStillSupported() {
        val flags = FakeFlags(numbers = mapOf(RemoteNumber.MinSupportedVersionCodeAndroid to 5L))

        assertNull(CheckForceUpdateUseCase(flags, InstalledAppInfo.android(versionCode = 5))())
    }

    @Test
    fun olderAndroidBuildMustUpdateThroughThePlayStore() {
        val flags = FakeFlags(numbers = mapOf(RemoteNumber.MinSupportedVersionCodeAndroid to 5L))

        val update = CheckForceUpdateUseCase(flags, InstalledAppInfo.android(versionCode = 4))()

        assertEquals(RequiredUpdate(RemoteText.StoreUrlAndroid.defaultValue), update)
    }

    @Test
    fun iosReadsItsOwnMinimumAndHasNoStoreLinkByDefault() {
        val flags = FakeFlags(
            numbers = mapOf(
                RemoteNumber.MinSupportedVersionCodeAndroid to 1L,
                RemoteNumber.MinSupportedVersionCodeIos to 9L,
            ),
        )

        assertNull(CheckForceUpdateUseCase(flags, InstalledAppInfo.android(versionCode = 4))())
        assertEquals(RequiredUpdate(storeUrl = null), CheckForceUpdateUseCase(flags, InstalledAppInfo.ios(4))())
    }

    @Test
    fun remoteStoreLinkIsTrimmed() {
        val flags = FakeFlags(
            numbers = mapOf(RemoteNumber.MinSupportedVersionCodeIos to 2L),
            texts = mapOf(RemoteText.StoreUrlIos to "  https://apps.apple.com/app/id1  "),
        )

        val update = CheckForceUpdateUseCase(flags, InstalledAppInfo.ios(versionCode = 1))()

        assertEquals(RequiredUpdate("https://apps.apple.com/app/id1"), update)
    }

    private class FakeFlags(
        private val numbers: Map<RemoteNumber, Long> = emptyMap(),
        private val texts: Map<RemoteText, String> = emptyMap(),
    ) : FeatureFlags {
        override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

        override fun number(setting: RemoteNumber): Long = numbers[setting] ?: setting.defaultValue

        override fun text(setting: RemoteText): String = texts[setting] ?: setting.defaultValue

        override suspend fun refresh() = Unit
    }
}
