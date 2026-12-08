package com.picmorrow.core.config

/** Reads [FeatureFlag] values. Reads never block: they return the last fetched value or the default. */
interface FeatureFlags {
    fun isEnabled(flag: FeatureFlag): Boolean

    /** Fetches new values and applies them. Safe to call offline; failures keep the current values. */
    suspend fun refresh()
}
