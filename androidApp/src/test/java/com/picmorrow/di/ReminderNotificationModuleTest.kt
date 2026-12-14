package com.picmorrow.di

import android.content.Context
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderActionHandler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationCanceller
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.Mockito

class ReminderNotificationModuleTest {
    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun resolvesOneNotifierForShowingAndClearingAndTheMarkAsDoneHandler() {
        val koin = startKoin {
            androidContext(Mockito.mock(Context::class.java))
            modules(
                reminderNotificationModule,
                module {
                    single<PhotoTaskListingRepository> { EmptyListingRepository }
                    single<AnalyticsTracker> { NoOpAnalyticsTracker }
                    single<CrashReporter> { NoOpCrashReporter }
                },
            )
        }.koin

        assertSame(koin.get<TaskReminderNotificationPublisher>(), koin.get<TaskReminderNotificationCanceller>())
        assertNotNull(koin.get<TaskReminderActionHandler>())
    }

    private object EmptyListingRepository : PhotoTaskListingRepository {
        override fun observeActive(): Flow<List<PhotoTask>> = emptyFlow()

        override fun observeCompleted(): Flow<List<PhotoTask>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long) = Unit
    }
}
