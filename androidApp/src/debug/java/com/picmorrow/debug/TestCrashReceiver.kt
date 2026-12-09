package com.picmorrow.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Debug builds only: crashes the app on purpose so you can check that Crashlytics reports arrive in
 * the picmorrow-dev console. Only adb can send it (the DUMP permission belongs to the shell):
 * `adb shell am broadcast -a com.picmorrow.debug.TEST_CRASH -p com.picmorrow.debug`, then open the
 * app again so the report is uploaded.
 */
class TestCrashReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        throw TestCrashException()
    }
}

/** The exception behind a test crash, so it is easy to find and ignore in Crashlytics. */
class TestCrashException : RuntimeException("Test crash from a Picmorrow debug build")
