package com.picmorrow.core.experiments

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import kotlin.test.Test
import kotlin.test.assertEquals

class ExperimentAssignmentsTest {
    private val experiment = Experiment("home_empty_state", listOf("control", "tips", "video"))

    @Test
    fun returnsTheVariantRemoteConfigAssigned() {
        assertEquals("tips", assignments(" tips ").variant(experiment))
    }

    @Test
    fun unknownOrMissingValuesFallBackToControl() {
        assertEquals("control", assignments("bogus").variant(experiment))
        assertEquals("control", assignments("").variant(experiment))
    }

    @Test
    fun withoutABackendEveryoneGetsControl() {
        val flags = object : FeatureFlags {
            override fun isEnabled(flag: FeatureFlag) = flag.defaultValue

            override fun number(setting: RemoteNumber) = setting.defaultValue

            override fun text(setting: RemoteText) = setting.defaultValue

            override suspend fun refresh() = Unit
        }

        assertEquals("control", ExperimentAssignments(flags, RecordingAnalyticsTracker()).variant(experiment))
    }

    @Test
    fun logsExposureOncePerExperiment() {
        val analytics = RecordingAnalyticsTracker()
        val assignments = assignments("video", analytics)
        val other = Experiment("camera_hint", listOf("off", "on"))

        assignments.variant(experiment)
        assignments.variant(experiment)
        assignments.variant(other)

        assertEquals(
            listOf<AnalyticsEvent>(
                AnalyticsEvent.ExperimentExposure("home_empty_state", "video"),
                AnalyticsEvent.ExperimentExposure("camera_hint", "off"),
            ),
            analytics.events,
        )
    }

    private fun assignments(
        remoteValue: String,
        analytics: RecordingAnalyticsTracker = RecordingAnalyticsTracker(),
    ) = ExperimentAssignments(ValueFlags(mapOf("home_empty_state" to remoteValue)), analytics)

    private class ValueFlags(private val values: Map<String, String>) : FeatureFlags {
        override fun isEnabled(flag: FeatureFlag) = flag.defaultValue

        override fun number(setting: RemoteNumber) = setting.defaultValue

        override fun text(setting: RemoteText) = setting.defaultValue

        override fun experimentValue(experiment: Experiment) = values[experiment.key] ?: experiment.control

        override suspend fun refresh() = Unit
    }
}
