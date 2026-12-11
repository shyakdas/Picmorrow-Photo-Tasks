package com.picmorrow.feature.announcement.domain

import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteText

/**
 * The announcement Remote Config currently holds, or null when there is none. A link is kept only
 * when it is https, so a typo in the console can't open something unexpected.
 */
class ReadAnnouncementUseCase(private val featureFlags: FeatureFlags) {
    operator fun invoke(): Announcement? {
        val id = featureFlags.text(RemoteText.AnnouncementId).trim()
        val message = featureFlags.text(RemoteText.AnnouncementMessage).trim()
        if (id.isEmpty() || message.isEmpty()) return null
        val level =
            if (featureFlags.text(RemoteText.AnnouncementLevel).trim().equals(WarningLevel, ignoreCase = true)) {
                AnnouncementLevel.Warning
            } else {
                AnnouncementLevel.Info
            }
        return Announcement(id = id, message = message, level = level, link = readLink())
    }

    private fun readLink(): AnnouncementLink? {
        val url = featureFlags.text(RemoteText.AnnouncementLinkUrl).trim()
        val isHttps = url.startsWith(HttpsPrefix, ignoreCase = true) && url.length > HttpsPrefix.length
        if (!isHttps) return null
        val label = featureFlags.text(RemoteText.AnnouncementLinkLabel).trim().ifEmpty { null }
        return AnnouncementLink(url = url, label = label)
    }

    private companion object {
        const val WarningLevel = "warning"
        const val HttpsPrefix = "https://"
    }
}
