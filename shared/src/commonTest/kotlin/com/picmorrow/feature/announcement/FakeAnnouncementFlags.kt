package com.picmorrow.feature.announcement

import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText

/** Remote settings for announcement tests: [texts] override defaults, [onRefresh] runs on refresh. */
class FakeAnnouncementFlags(
    var texts: Map<RemoteText, String> = emptyMap(),
    private val onRefresh: FakeAnnouncementFlags.() -> Unit = {},
) : FeatureFlags {
    var refreshes = 0
        private set

    override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

    override fun number(setting: RemoteNumber): Long = setting.defaultValue

    override fun text(setting: RemoteText): String = texts[setting] ?: setting.defaultValue

    override suspend fun refresh() {
        refreshes++
        onRefresh()
    }
}
