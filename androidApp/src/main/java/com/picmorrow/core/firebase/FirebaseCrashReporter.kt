package com.picmorrow.core.firebase

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.picmorrow.core.crash.CrashReporter

/** Sends breadcrumbs and caught errors to Firebase Crashlytics. Crashes are captured on their own. */
class FirebaseCrashReporter(private val crashlytics: FirebaseCrashlytics) : CrashReporter {
    override fun log(message: String) {
        crashlytics.log(message)
    }

    override fun recordNonFatal(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    override fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomKey(key, value)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        crashlytics.isCrashlyticsCollectionEnabled = enabled
    }
}
