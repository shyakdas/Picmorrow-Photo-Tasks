package com.picmorrow.core.crash

/** Keeps every breadcrumb, non-fatal and custom key it is given, so tests can check what was reported. */
class RecordingCrashReporter : CrashReporter {
    val logs = mutableListOf<String>()
    val nonFatals = mutableListOf<Throwable>()
    val customKeys = mutableMapOf<String, String>()
    var collectionEnabled: Boolean? = null

    override fun log(message: String) {
        logs += message
    }

    override fun recordNonFatal(throwable: Throwable) {
        nonFatals += throwable
    }

    override fun setCustomKey(key: String, value: String) {
        customKeys[key] = value
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        collectionEnabled = enabled
    }
}
