package com.picmorrow.feature.announcement.presentation

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.config.RemoteText
import com.picmorrow.core.crash.RecordingCrashReporter
import com.picmorrow.feature.announcement.FakeAnnouncementFlags
import com.picmorrow.feature.announcement.data.AnnouncementPreferencesDataSource
import com.picmorrow.feature.announcement.domain.Announcement
import com.picmorrow.feature.announcement.domain.DismissedAnnouncementRepository
import com.picmorrow.feature.announcement.domain.ReadAnnouncementUseCase
import com.picmorrow.feature.settings.data.InMemoryPreferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class AnnouncementViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheAnnouncementAlreadyOnTheDevice() = runTest(dispatcher) {
        val viewModel = viewModel(FakeAnnouncementFlags(outage))

        advanceUntilIdle()

        assertEquals("outage-1", viewModel.announcement.value?.id)
    }

    @Test
    fun showsAnAnnouncementThatArrivesWithFreshValues() = runTest(dispatcher) {
        val flags = FakeAnnouncementFlags { texts = outage }
        val viewModel = viewModel(flags)

        advanceUntilIdle()

        assertEquals(1, flags.refreshes)
        assertEquals("Reminders may be late", viewModel.announcement.value?.message)
    }

    @Test
    fun aRefreshThatFailsKeepsWhatIsThere() = runTest(dispatcher) {
        val flags = FakeAnnouncementFlags(outage) { error("offline") }
        val viewModel = viewModel(flags)

        advanceUntilIdle()

        assertEquals("outage-1", viewModel.announcement.value?.id)
    }

    @Test
    fun dismissHidesThatAnnouncementButNotANewOne() = runTest(dispatcher) {
        val dataStore = InMemoryPreferencesDataStore()
        val first = viewModel(FakeAnnouncementFlags(outage), dataStore)
        advanceUntilIdle()

        first.onDismiss(first.announcement.value!!)
        advanceUntilIdle()
        assertNull(first.announcement.value)

        val sameAgain = viewModel(FakeAnnouncementFlags(outage), dataStore)
        advanceUntilIdle()
        assertNull(sameAgain.announcement.value)

        val next = viewModel(FakeAnnouncementFlags(outage + (RemoteText.AnnouncementId to "outage-2")), dataStore)
        advanceUntilIdle()
        assertEquals("outage-2", next.announcement.value?.id)
    }

    @Test
    fun aDismissThatCannotBeSavedDoesNotCrash() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val crashReporter = RecordingCrashReporter()
        val flags = FakeAnnouncementFlags(outage)
        val viewModel =
            AnnouncementViewModel(
                readAnnouncement = ReadAnnouncementUseCase(flags),
                featureFlags = flags,
                repository = FailingDismissRepository,
                analytics = analytics,
                crashReporter = crashReporter,
            )
        advanceUntilIdle()

        viewModel.onDismiss(viewModel.announcement.value!!)
        advanceUntilIdle()

        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.AnnouncementDismissed("outage-1")), analytics.events)
        assertEquals("outage-1", viewModel.announcement.value?.id)
        assertEquals(listOf("disk full"), crashReporter.nonFatals.map { it.message })
    }

    @Test
    fun logsShownOncePerAnnouncementAndEachChoice() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val viewModel = viewModel(FakeAnnouncementFlags(outage), analytics = analytics)
        val announcement = Announcement(id = "outage-1", message = "Reminders may be late")

        viewModel.onShown(announcement)
        viewModel.onShown(announcement)
        viewModel.onLinkOpened(announcement)
        viewModel.onDismiss(announcement)
        advanceUntilIdle()

        assertEquals(
            listOf(
                AnalyticsEvent.AnnouncementShown("outage-1"),
                AnalyticsEvent.AnnouncementLinkOpened("outage-1"),
                AnalyticsEvent.AnnouncementDismissed("outage-1"),
            ),
            analytics.events,
        )
    }

    private fun viewModel(
        flags: FakeAnnouncementFlags,
        dataStore: InMemoryPreferencesDataStore = InMemoryPreferencesDataStore(),
        analytics: RecordingAnalyticsTracker = RecordingAnalyticsTracker(),
    ) = AnnouncementViewModel(
        readAnnouncement = ReadAnnouncementUseCase(flags),
        featureFlags = flags,
        repository = AnnouncementPreferencesDataSource(dataStore),
        analytics = analytics,
    )

    private object FailingDismissRepository : DismissedAnnouncementRepository {
        override val dismissedId: Flow<String?> = flowOf(null)

        override suspend fun dismiss(id: String) {
            error("disk full")
        }
    }

    private companion object {
        val outage =
            mapOf(
                RemoteText.AnnouncementId to "outage-1",
                RemoteText.AnnouncementMessage to "Reminders may be late",
                RemoteText.AnnouncementLevel to "warning",
            )
    }
}
