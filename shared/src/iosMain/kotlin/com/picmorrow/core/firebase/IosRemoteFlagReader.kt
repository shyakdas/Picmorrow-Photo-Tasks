package com.picmorrow.core.firebase

/**
 * Reads Remote Config values. Implemented in Swift (FirebaseRemoteConfig), which also fetches new
 * values at launch, so Kotlin never waits on the network.
 */
interface IosRemoteFlagReader {
    fun boolValue(key: String, defaultValue: Boolean): Boolean

    fun longValue(key: String, defaultValue: Long): Long

    fun stringValue(key: String, defaultValue: String): String
}
