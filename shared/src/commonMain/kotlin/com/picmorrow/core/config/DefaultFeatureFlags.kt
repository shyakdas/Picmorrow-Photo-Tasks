package com.picmorrow.core.config

/** Always returns each flag's default. Used where no remote config backend is wired yet. */
object DefaultFeatureFlags : FeatureFlags {
    override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

    override suspend fun refresh() = Unit
}
