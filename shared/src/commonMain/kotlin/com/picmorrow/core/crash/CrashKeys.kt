package com.picmorrow.core.crash

/** Crashlytics custom keys the app sets (see [CrashReporter.setCustomKey]). Names match MoneyTrack's. */
object CrashKeys {
    /** The screen that was open, as in its screen_view. */
    const val Screen = "screen"

    /** The name of the last analytics event logged. */
    const val LastEvent = "last_event"
    const val VersionName = "version_name"
    const val VersionCode = "version_code"

    /** `debug` or `release`. */
    const val BuildType = "build_type"
}
