package com.picmorrow.core.crash

import kotlin.test.Test

class NoOpCrashReporterTest {
    @Test
    fun acceptsEveryReport() {
        NoOpCrashReporter.log("breadcrumb")
        NoOpCrashReporter.recordNonFatal(IllegalStateException("boom"))
        NoOpCrashReporter.setCustomKey(CrashKeys.Screen, "home")
        NoOpCrashReporter.setCollectionEnabled(false)
    }

    @Test
    fun reportersWithoutCustomKeysIgnoreThem() {
        val reporter = object : CrashReporter {
            override fun log(message: String) = Unit

            override fun recordNonFatal(throwable: Throwable) = Unit

            override fun setCollectionEnabled(enabled: Boolean) = Unit
        }

        reporter.setCustomKey(CrashKeys.Screen, "home")
    }
}
