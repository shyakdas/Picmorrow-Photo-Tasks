package com.picmorrow.core.config

/**
 * Reads remote settings: [FeatureFlag] switches, [RemoteNumber]s and [RemoteText]s. Reads never block:
 * they return the last fetched value or the default.
 */
interface FeatureFlags {
    fun isEnabled(flag: FeatureFlag): Boolean

    fun number(setting: RemoteNumber): Long

    fun text(setting: RemoteText): String

    /** Fetches new values and applies them. Safe to call offline; failures keep the current values. */
    suspend fun refresh()
}
