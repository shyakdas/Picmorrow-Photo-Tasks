package com.picmorrow.core.config

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FeatureFlagTest {
    @Test
    fun defaultsListEveryFlagByKey() {
        val defaults = FeatureFlag.defaults()

        assertEquals(FeatureFlag.entries.size, defaults.size)
        FeatureFlag.entries.forEach { assertEquals(it.defaultValue, defaults[it.key]) }
    }

    @Test
    fun keysAreUniqueSnakeCase() {
        val keys = FeatureFlag.entries.map { it.key }

        assertEquals(keys.size, keys.toSet().size)
        keys.forEach { assertTrue(it.matches(Regex("^[a-z][a-z0-9_]*$")), "bad key $it") }
    }

    @Test
    fun defaultFeatureFlagsReturnDefaultsEvenAfterRefresh() =
        runTest {
            DefaultFeatureFlags.refresh()

            FeatureFlag.entries.forEach { assertEquals(it.defaultValue, DefaultFeatureFlags.isEnabled(it)) }
        }
}
