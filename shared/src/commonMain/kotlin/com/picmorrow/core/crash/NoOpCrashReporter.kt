package com.picmorrow.core.crash

/** Ignores every report. Used where no crash backend is wired yet (iOS until Firebase is added there). */
object NoOpCrashReporter : CrashReporter {
    override fun log(message: String) = Unit

    override fun recordNonFatal(throwable: Throwable) = Unit

    override fun setCustomKey(key: String, value: String) = Unit

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}
