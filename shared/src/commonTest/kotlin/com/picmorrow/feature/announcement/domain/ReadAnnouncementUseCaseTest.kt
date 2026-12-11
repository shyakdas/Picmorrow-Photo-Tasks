package com.picmorrow.feature.announcement.domain

import com.picmorrow.core.config.RemoteText
import com.picmorrow.feature.announcement.FakeAnnouncementFlags
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReadAnnouncementUseCaseTest {
    @Test
    fun defaultsShowNothing() {
        assertNull(ReadAnnouncementUseCase(FakeAnnouncementFlags())())
    }

    @Test
    fun needsBothAnIdAndAMessage() {
        assertNull(read(RemoteText.AnnouncementMessage to "Sync is down"))
        assertNull(read(RemoteText.AnnouncementId to "outage-1", RemoteText.AnnouncementMessage to "  "))
    }

    @Test
    fun readsAnInfoAnnouncementWithoutALink() {
        val announcement = read(
            RemoteText.AnnouncementId to " news-1 ",
            RemoteText.AnnouncementMessage to " New: share cards ",
        )

        assertEquals(Announcement(id = "news-1", message = "New: share cards"), announcement)
    }

    @Test
    fun warningLevelIsCaseInsensitiveAndAnythingElseIsInfo() {
        val warning = read(
            RemoteText.AnnouncementId to "outage-1",
            RemoteText.AnnouncementMessage to "Reminders may be late",
            RemoteText.AnnouncementLevel to "WARNING",
        )
        val other = read(
            RemoteText.AnnouncementId to "news-1",
            RemoteText.AnnouncementMessage to "Hello",
            RemoteText.AnnouncementLevel to "loud",
        )

        assertEquals(AnnouncementLevel.Warning, warning?.level)
        assertEquals(AnnouncementLevel.Info, other?.level)
    }

    @Test
    fun keepsAnHttpsLinkWithItsLabel() {
        val announcement = read(
            RemoteText.AnnouncementId to "news-1",
            RemoteText.AnnouncementMessage to "Hello",
            RemoteText.AnnouncementLinkUrl to " https://picmorrow.app/news ",
            RemoteText.AnnouncementLinkLabel to "Read more",
        )

        assertEquals(AnnouncementLink("https://picmorrow.app/news", "Read more"), announcement?.link)
    }

    @Test
    fun linkWithoutALabelUsesTheBannersOwn() {
        val announcement = read(
            RemoteText.AnnouncementId to "news-1",
            RemoteText.AnnouncementMessage to "Hello",
            RemoteText.AnnouncementLinkUrl to "https://picmorrow.app/news",
        )

        assertEquals(AnnouncementLink("https://picmorrow.app/news", null), announcement?.link)
    }

    @Test
    fun dropsLinksThatAreNotHttps() {
        listOf("http://picmorrow.app", "javascript:alert(1)", "picmorrow.app", "https://").forEach { url ->
            val announcement = read(
                RemoteText.AnnouncementId to "news-1",
                RemoteText.AnnouncementMessage to "Hello",
                RemoteText.AnnouncementLinkUrl to url,
            )
            assertNull(announcement?.link, "kept $url")
        }
    }

    private fun read(vararg texts: Pair<RemoteText, String>): Announcement? =
        ReadAnnouncementUseCase(FakeAnnouncementFlags(texts.toMap()))()
}
