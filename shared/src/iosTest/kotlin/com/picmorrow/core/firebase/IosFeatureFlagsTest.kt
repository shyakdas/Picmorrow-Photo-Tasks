package com.picmorrow.core.firebase

import com.picmorrow.core.config.FeatureFlag
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class IosFeatureFlagsTest {
    @Test
    fun readsEachFlagByKeyWithItsDefault() {
        val asked = mutableListOf<Pair<String, Boolean>>()
        val flags =
            IosFeatureFlags(
                object : IosRemoteFlagReader {
                    override fun boolValue(key: String, defaultValue: Boolean): Boolean {
                        asked += key to defaultValue
                        return false
                    }
                },
            )

        assertFalse(flags.isEnabled(FeatureFlag.AiAutofillEnabled))
        assertEquals(listOf("ai_autofill_enabled" to true), asked)
    }

    @Test
    fun refreshDoesNothing() =
        runTest {
            IosFeatureFlags(
                object : IosRemoteFlagReader {
                    override fun boolValue(key: String, defaultValue: Boolean): Boolean = defaultValue
                },
            ).refresh()
        }
}
