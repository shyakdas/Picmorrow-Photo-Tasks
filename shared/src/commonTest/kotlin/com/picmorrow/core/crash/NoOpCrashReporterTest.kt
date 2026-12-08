package com.picmorrow.core.crash

import kotlin.test.Test

class NoOpCrashReporterTest {
    @Test
    fun acceptsEveryReport() {
        NoOpCrashReporter.log("breadcrumb")
        NoOpCrashReporter.recordNonFatal(IllegalStateException("boom"))
        NoOpCrashReporter.setCollectionEnabled(false)
    }
}
