package com.picmorrow.core.performance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PerformanceMonitorTest {
    @Test
    fun noOpMonitorAcceptsEveryCall() {
        val trace = NoOpPerformanceMonitor.createTrace(TraceName.PhotoTextRead)
        trace.start()
        trace.putMetric(TraceMetric.TextLines, 3L)
        trace.putAttribute("source", "camera")
        trace.stop()
        NoOpPerformanceMonitor.setCollectionEnabled(false)
    }

    @Test
    fun measureStartsAndStopsAroundTheBlock() {
        val trace = RecordingTrace()

        val result = trace.measure {
            trace.calls += "block"
            42
        }

        assertEquals(42, result)
        assertEquals(listOf("start", "block", "stop"), trace.calls)
    }

    @Test
    fun measureStopsWhenTheBlockThrows() {
        val trace = RecordingTrace()

        assertFailsWith<IllegalStateException> {
            trace.measure { throw IllegalStateException("boom") }
        }

        assertEquals(listOf("start", "stop"), trace.calls)
    }

    @Test
    fun traceNamesFollowFirebaseRules() {
        listOf(TraceName.PhotoTextRead, TraceMetric.TextLines).forEach { name ->
            assertEquals(false, name.startsWith("_"))
            assertEquals(true, name.length <= 100)
        }
    }

    private class RecordingTrace : PerformanceTrace {
        val calls = mutableListOf<String>()

        override fun start() {
            calls += "start"
        }

        override fun putMetric(name: String, value: Long) {
            calls += "metric $name=$value"
        }

        override fun putAttribute(name: String, value: String) {
            calls += "attribute $name=$value"
        }

        override fun stop() {
            calls += "stop"
        }
    }
}
