package com.picmorrow.core.firebase

import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.core.experiments.Experiment
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class IosFeatureFlagsTest {
    @Test
    fun readsEachFlagByKeyWithItsDefault() {
        val reader = RecordingReader()
        val flags = IosFeatureFlags(reader)

        assertFalse(flags.isEnabled(FeatureFlag.AiAutofillEnabled))
        assertEquals(listOf<Pair<String, Any>>("ai_autofill_enabled" to true), reader.asked)
    }

    @Test
    fun readsNumbersAndTextByKeyWithTheirDefaults() {
        val reader = RecordingReader()
        val flags = IosFeatureFlags(reader)

        assertEquals(7L, flags.number(RemoteNumber.MinSupportedVersionCodeIos))
        assertEquals("remote", flags.text(RemoteText.StoreUrlIos))
        assertEquals(
            listOf<Pair<String, Any>>("min_supported_version_code_ios" to 0L, "store_url_ios" to ""),
            reader.asked,
        )
    }

    @Test
    fun readsAnExperimentByKeyWithItsControl() {
        val reader = RecordingReader()

        assertEquals(
            "remote",
            IosFeatureFlags(reader).experimentValue(Experiment("home_empty_state", listOf("control", "tips"))),
        )
        assertEquals(listOf<Pair<String, Any>>("home_empty_state" to "control"), reader.asked)
    }

    @Test
    fun refreshDoesNothing() =
        runTest {
            IosFeatureFlags(RecordingReader()).refresh()
        }

    private class RecordingReader : IosRemoteFlagReader {
        val asked = mutableListOf<Pair<String, Any>>()

        override fun boolValue(key: String, defaultValue: Boolean): Boolean {
            asked += key to defaultValue
            return false
        }

        override fun longValue(key: String, defaultValue: Long): Long {
            asked += key to defaultValue
            return 7L
        }

        override fun stringValue(key: String, defaultValue: String): String {
            asked += key to defaultValue
            return "remote"
        }
    }
}
