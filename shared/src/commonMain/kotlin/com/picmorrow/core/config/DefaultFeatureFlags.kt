package com.picmorrow.core.config

/** Always returns each setting's default. Used where no remote config backend is wired yet. */
object DefaultFeatureFlags : FeatureFlags {
    override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

    override fun number(setting: RemoteNumber): Long = setting.defaultValue

    override fun text(setting: RemoteText): String = setting.defaultValue

    override suspend fun refresh() = Unit
}
