package com.picmorrow.core.performance

/**
 * Times slow work on the device (Firebase Performance Monitoring on Android and iOS). App start,
 * screen rendering and frozen frames are measured on their own; this is for custom traces.
 * Never put photo text or task titles in a trace name, metric or attribute.
 */
interface PerformanceMonitor {
    /** A trace that is not running yet: call [PerformanceTrace.start], or use [measure]. */
    fun createTrace(name: String): PerformanceTrace

    fun setCollectionEnabled(enabled: Boolean)
}

/** One timed piece of work, with optional counts ([putMetric]) and labels ([putAttribute]). */
interface PerformanceTrace {
    fun start()

    fun putMetric(name: String, value: Long)

    fun putAttribute(name: String, value: String)

    fun stop()
}

/** Starts this trace, runs [block] and stops the trace, even when [block] throws. */
inline fun <T> PerformanceTrace.measure(block: (PerformanceTrace) -> T): T {
    start()
    try {
        return block(this)
    } finally {
        stop()
    }
}

/** Custom trace names, as they appear in the Firebase console. */
object TraceName {
    /** Reading a photo's text on the device (ML Kit / Apple Vision). */
    const val PhotoTextRead = "photo_text_read"
}

/** Custom metric names. */
object TraceMetric {
    /** How many lines of text a photo held. */
    const val TextLines = "text_lines"
}
