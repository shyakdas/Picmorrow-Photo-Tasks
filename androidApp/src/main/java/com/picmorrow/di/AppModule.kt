package com.picmorrow.di

import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.picmorrow.BuildConfig
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.BreadcrumbAnalyticsTracker
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.firebase.FirebaseAnalyticsTracker
import com.picmorrow.core.firebase.FirebaseCrashReporter
import com.picmorrow.core.firebase.FirebaseFeatureFlags
import com.picmorrow.core.firebase.FirebasePerformanceMonitor
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.feature.appupdate.data.PlayInAppUpdateController
import com.picmorrow.feature.appupdate.domain.InstalledAppInfo
import com.picmorrow.feature.appupdate.domain.SoftUpdateController
import com.picmorrow.feature.camera.data.CameraPermissionRequestTracker
import com.picmorrow.feature.phototasks.data.reading.MlKitPhotoLabeler
import com.picmorrow.feature.phototasks.data.reading.MlKitPhotoTextReader
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderNotifier
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderScheduler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderActionHandler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderAlarmHandler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderDelivery
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationCanceller
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.review.data.PlayReviewPrompter
import com.picmorrow.feature.review.domain.ReviewPrompter
import com.picmorrow.feature.taskdetails.data.AndroidTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Background scope for reminder alarms and rescheduling; lives as long as the app process. */
val ReminderScopeQualifier = named("reminder-scope")

/** Remote Config refetch interval: every launch in debug builds, twice a day in release. */
private const val ReleaseRemoteConfigFetchIntervalSeconds = 12L * 60 * 60

/**
 * Firebase Analytics, Crashlytics, Remote Config and Performance Monitoring. Debug builds
 * (`com.picmorrow.debug`) report to the picmorrow-dev Firebase project and release builds to
 * picmorrow-prod, through the google-services.json in `src/debug` and `src/release`.
 */
internal val firebaseModule = module {
    // Every event and screen view goes through BreadcrumbAnalyticsTracker, which also gives Crashlytics
    // the current screen and last event.
    single<AnalyticsTracker> {
        BreadcrumbAnalyticsTracker(
            delegate = FirebaseAnalyticsTracker(FirebaseAnalytics.getInstance(androidContext())),
            crashReporter = get(),
        )
    }
    single<CrashReporter> { FirebaseCrashReporter(FirebaseCrashlytics.getInstance()) }
    single<PerformanceMonitor> { FirebasePerformanceMonitor(FirebasePerformance.getInstance()) }
    single<FeatureFlags> {
        FirebaseFeatureFlags(
            remoteConfig = FirebaseRemoteConfig.getInstance(),
            minimumFetchIntervalSeconds = if (BuildConfig.DEBUG) 0L else ReleaseRemoteConfigFetchIntervalSeconds,
        )
    }
}

/**
 * Reminder notifications and the work behind their "Mark as done" button. Declared before [appModule],
 * which includes it, so it is initialised first.
 */
internal val reminderNotificationModule = module {
    single { AndroidTaskReminderNotifier(androidContext()) }
    single<TaskReminderNotificationPublisher> { get<AndroidTaskReminderNotifier>() }
    single<TaskReminderNotificationCanceller> { get<AndroidTaskReminderNotifier>() }
    single {
        TaskReminderActionHandler(
            repository = get(),
            notificationCanceller = get(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            nowMillis = System::currentTimeMillis,
            analytics = get(),
            crashReporter = get(),
        )
    }
}

val appModule = module {
    includes(sharedDataModule, sharedUiModule, reminderNotificationModule, firebaseModule)

    single { CameraPermissionRequestTracker(androidContext()) }
    single { InstalledAppInfo.android(versionCode = BuildConfig.VERSION_CODE) }
    single { PlayInAppUpdateController(AppUpdateManagerFactory.create(androidContext())) }
    single<SoftUpdateController> { get<PlayInAppUpdateController>() }
    single { PlayReviewPrompter(ReviewManagerFactory.create(androidContext())) }
    single<ReviewPrompter> { get<PlayReviewPrompter>() }

    single(ReminderScopeQualifier) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single<TaskReminderScheduler> { AndroidTaskReminderScheduler(androidContext()) }
    singleOf(::TaskReminderDelivery)
    single {
        TaskReminderAlarmHandler(delivery = get(), scope = get(ReminderScopeQualifier), crashReporter = get())
    }
    single {
        TaskReminderRescheduler(
            dao = get(),
            scheduler = get(),
            crashReporter = get(),
            nowMillis = System::currentTimeMillis,
        )
    }

    single<TaskPhotoStorage> { AndroidTaskPhotoStorage(androidContext()) }
    single<PhotoTextReader> { MlKitPhotoTextReader(androidContext()) }
    single<PhotoLabeler> { MlKitPhotoLabeler(androidContext()) }
}
