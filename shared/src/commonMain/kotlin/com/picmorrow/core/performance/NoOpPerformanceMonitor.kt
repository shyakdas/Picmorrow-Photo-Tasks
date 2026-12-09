package com.picmorrow.core.performance

/** Measures nothing. Used in tests and in builds without Firebase. */
object NoOpPerformanceMonitor : PerformanceMonitor {
    override fun createTrace(name: String): PerformanceTrace = NoOpPerformanceTrace

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}

private object NoOpPerformanceTrace : PerformanceTrace {
    override fun start() = Unit

    override fun putMetric(name: String, value: Long) = Unit

    override fun putAttribute(name: String, value: String) = Unit

    override fun stop() = Unit
}
