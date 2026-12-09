package com.picmorrow.feature.appupdate.data

import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoteConfigSoftUpdateControllerTest {
    @Test
    fun newerVersionWithAStoreLinkIsOffered() {
        val controller = controller(latest = 3L, storeUrl = " https://apps.apple.com/app/id1 ")

        controller.check()

        assertEquals(SoftUpdateState.Available("https://apps.apple.com/app/id1"), controller.state.value)
    }

    @Test
    fun sameVersionIsNotOffered() {
        val controller = controller(latest = 2L, storeUrl = "https://apps.apple.com/app/id1")

        controller.check()

        assertEquals(SoftUpdateState.None, controller.state.value)
    }

    @Test
    fun noStoreLinkMeansNothingToOffer() {
        val controller = controller(latest = 9L, storeUrl = "")

        controller.check()

        assertEquals(SoftUpdateState.None, controller.state.value)
    }

    @Test
    fun laterHidesTheOfferForTheRestOfTheLaunch() {
        val controller = controller(latest = 3L, storeUrl = "https://apps.apple.com/app/id1")
        controller.check()

        controller.dismiss()
        controller.check()

        assertEquals(SoftUpdateState.None, controller.state.value)
    }

    @Test
    fun updateHidesTheOfferAndRestartDoesNothing() {
        val controller = controller(latest = 3L, storeUrl = "https://apps.apple.com/app/id1")
        controller.check()

        controller.startUpdate()
        controller.completeUpdate()

        assertEquals(SoftUpdateState.None, controller.state.value)
    }

    private fun controller(latest: Long, storeUrl: String) = RemoteConfigSoftUpdateController(
        featureFlags = FakeFlags(latest, storeUrl),
        installedVersionCode = 2,
    )

    private class FakeFlags(private val latest: Long, private val storeUrl: String) : FeatureFlags {
        override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

        override fun number(setting: RemoteNumber): Long =
            if (setting == RemoteNumber.LatestVersionCodeIos) latest else setting.defaultValue

        override fun text(setting: RemoteText): String =
            if (setting == RemoteText.StoreUrlIos) storeUrl else setting.defaultValue

        override suspend fun refresh() = Unit
    }
}
