package com.picmorrow.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.picmorrow.core.crash.CrashReporter
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Debug builds only: lets you check that Crashlytics reports arrive in the picmorrow-dev console.
 * Only adb can send these (the DUMP permission belongs to the shell):
 * - `adb shell am broadcast -a com.picmorrow.debug.TEST_CRASH -p com.picmorrow.debug` crashes the
 *   app on purpose; open the app again so the report is uploaded.
 * - `adb shell am broadcast -a com.picmorrow.debug.TEST_NON_FATAL -p com.picmorrow.debug` records a
 *   non-fatal error through the app's own crash reporter, the same path every caught error takes.
 */
class TestCrashReceiver : BroadcastReceiver(), KoinComponent {
    private val crashReporter: CrashReporter by inject()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ActionCrash -> throw TestCrashException()
            ActionNonFatal -> {
                crashReporter.log("debug: test non-fatal requested")
                crashReporter.recordNonFatal(TestNonFatalException())
            }
        }
    }

    companion object {
        const val ActionCrash = "com.picmorrow.debug.TEST_CRASH"
        const val ActionNonFatal = "com.picmorrow.debug.TEST_NON_FATAL"
    }
}

/** The exception behind a test crash, so it is easy to find and ignore in Crashlytics. */
class TestCrashException : RuntimeException("Test crash from a Picmorrow debug build")

/** The error behind a test non-fatal report, so it is easy to find and ignore in Crashlytics. */
class TestNonFatalException : RuntimeException("Test non-fatal error from a Picmorrow debug build")
