package com.picmorrow.core.experiments

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ExperimentTest {
    @Test
    fun theFirstVariantIsTheControl() {
        assertEquals("control", Experiment("home_empty_state", listOf("control", "tips")).control)
    }

    @Test
    fun rejectsBadDefinitions() {
        assertFailsWith<IllegalArgumentException> { Experiment("Home Empty", listOf("control")) }
        assertFailsWith<IllegalArgumentException> { Experiment("home_empty_state", emptyList()) }
        assertFailsWith<IllegalArgumentException> { Experiment("home_empty_state", listOf("a", "a")) }
    }

    @Test
    fun defaultsAreEachControl() {
        val experiments = listOf(
            Experiment("home_empty_state", listOf("control", "tips")),
            Experiment("camera_hint", listOf("off", "on")),
        )

        assertEquals(mapOf("home_empty_state" to "control", "camera_hint" to "off"), Experiments.defaults(experiments))
    }

    @Test
    fun registeredExperimentsHaveUniqueKeys() {
        val keys = Experiments.all.map { it.key }

        assertEquals(keys.size, keys.toSet().size)
        assertTrue(Experiments.defaults().keys.all { it in keys })
    }
}
