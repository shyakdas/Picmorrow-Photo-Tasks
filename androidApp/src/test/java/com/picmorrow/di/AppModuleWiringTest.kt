package com.picmorrow.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.BreadcrumbAnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderAlarmHandler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito

/** Builds the real definitions from [appModule] and [firebaseModule], with fakes for what needs a device. */
class AppModuleWiringTest {
    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun analyticsGoesThroughTheBreadcrumbTracker() {
        Mockito.mockStatic(FirebaseAnalytics::class.java).use { firebase ->
            firebase.`when`<FirebaseAnalytics> { FirebaseAnalytics.getInstance(any()) }
                .thenReturn(Mockito.mock(FirebaseAnalytics::class.java))
            val koin = startKoin {
                allowOverride(true)
                androidContext(Mockito.mock(Context::class.java))
                modules(firebaseModule, module { single<CrashReporter> { NoOpCrashReporter } })
            }.koin

            assertTrue(koin.get<AnalyticsTracker>() is BreadcrumbAnalyticsTracker)
        }
    }

    @Test
    fun reminderHandlersAreBuiltWithTheCrashReporter() {
        val koin = startKoin {
            allowOverride(true)
            androidContext(Mockito.mock(Context::class.java))
            modules(
                appModule,
                module {
                    single<PhotoTaskDao> { Mockito.mock(PhotoTaskDao::class.java) }
                    single<TaskReminderScheduler> { Mockito.mock(TaskReminderScheduler::class.java) }
                    single<TaskReminderNotificationPublisher> {
                        Mockito.mock(TaskReminderNotificationPublisher::class.java)
                    }
                    single<AnalyticsTracker> { NoOpAnalyticsTracker }
                    single<CrashReporter> { NoOpCrashReporter }
                },
            )
        }.koin

        assertNotNull(koin.get<TaskReminderAlarmHandler>())
        assertNotNull(koin.get<TaskReminderRescheduler>())
    }
}
