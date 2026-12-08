package com.picmorrow.core.crash

/**
 * Reports problems the app recovers from. Crashes are captured automatically on Android by
 * Firebase Crashlytics; this is for errors we catch. Never put photo text or task titles in a log.
 */
interface CrashReporter {
    /** Adds a breadcrumb that is attached to the next crash or non-fatal report. */
    fun log(message: String)

    fun recordNonFatal(throwable: Throwable)

    fun setCollectionEnabled(enabled: Boolean)
}
