package com.picmorrow.core.firebase

/**
 * Reads a Remote Config boolean. Implemented in Swift (FirebaseRemoteConfig), which also fetches new
 * values at launch, so Kotlin never waits on the network.
 */
interface IosRemoteFlagReader {
    fun boolValue(key: String, defaultValue: Boolean): Boolean
}
