package com.picmorrow.app

import androidx.compose.ui.window.ComposeUIViewController
import co.touchlab.kermit.Logger
import com.picmorrow.PicmorrowApp
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.BreadcrumbAnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.excludeAppDataFromBackup
import com.picmorrow.core.config.DefaultFeatureFlags
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.crash.CrashKeys
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.core.firebase.IosFeatureFlags
import com.picmorrow.core.firebase.IosRemoteFlagReader
import com.picmorrow.core.performance.NoOpPerformanceMonitor
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.di.sharedDataModule
import com.picmorrow.di.sharedUiModule
import com.picmorrow.feature.appupdate.data.RemoteConfigSoftUpdateController
import com.picmorrow.feature.appupdate.domain.InstalledAppInfo
import com.picmorrow.feature.appupdate.domain.SoftUpdateController
import com.picmorrow.feature.phototasks.data.reminder.IosTaskReminderScheduler
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import com.picmorrow.feature.review.data.IosReviewPrompter
import com.picmorrow.feature.review.domain.ReviewPrompter
import com.picmorrow.feature.taskdetails.data.IosTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.navigation.WebLinks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform
import kotlin.native.setUnhandledExceptionHook
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Entry points the Swift app calls: `PicmorrowIos.shared.start()` and friends. */
@Suppress("TooManyFunctions") // The one facade Swift sees; each function is a separate entry point.
object PicmorrowIos {
    private const val LogTag = "PicmorrowIos"
    private val pendingRoutes = Channel<String>(Channel.BUFFERED)
    private val deepLinkRoutes = pendingRoutes.receiveAsFlow()

    private val iosAppModule = module {
        single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
        single<TaskReminderScheduler> { IosTaskReminderScheduler(get(), get()) }
        single<TaskPhotoStorage> { IosTaskPhotoStorage() }
        single { InstalledAppInfo.ios(versionCode = bundleVersion().code) }
        single<SoftUpdateController> {
            RemoteConfigSoftUpdateController(featureFlags = get(), installedVersionCode = bundleVersion().code)
        }
        single<ReviewPrompter> { IosReviewPrompter() }
    }

    /**
     * Starts dependency injection without Firebase (no GoogleService-Info.plist in the build, e.g. CI):
     * events, crash reports, traces and remote flags are no-ops. Call once, before showing any UI.
     */
    fun start() {
        startWith(
            module {
                single<AnalyticsTracker> { NoOpAnalyticsTracker }
                single<CrashReporter> { NoOpCrashReporter }
                single<PerformanceMonitor> { NoOpPerformanceMonitor }
                single<FeatureFlags> { DefaultFeatureFlags }
            },
        )
    }

    /**
     * Starts dependency injection with Firebase, whose Swift wrappers are passed in. Call once, after
     * `FirebaseApp.configure()` and before showing any UI.
     */
    fun startWithFirebase(
        analytics: AnalyticsTracker,
        crashReporter: CrashReporter,
        performanceMonitor: PerformanceMonitor,
        flagReader: IosRemoteFlagReader,
    ) {
        reportUncaughtKotlinExceptions(crashReporter)
        setVersionKeys(crashReporter)
        startWith(
            module {
                single<AnalyticsTracker> { BreadcrumbAnalyticsTracker(analytics, crashReporter) }
                single<CrashReporter> { crashReporter }
                single<PerformanceMonitor> { performanceMonitor }
                single<FeatureFlags> { IosFeatureFlags(flagReader) }
            },
        )
    }

    /** Every Crashlytics report says which build it came from, as on Android. */
    @OptIn(ExperimentalNativeApi::class)
    private fun setVersionKeys(crashReporter: CrashReporter) {
        val version = bundleVersion()
        crashReporter.setCustomKey(CrashKeys.VersionName, version.name)
        crashReporter.setCustomKey(CrashKeys.VersionCode, version.code.toString())
        crashReporter.setCustomKey(CrashKeys.BuildType, if (Platform.isDebugBinary) "debug" else "release")
    }

    /**
     * A Kotlin exception nobody catches ends the app with a native crash whose stack shows only
     * Kotlin runtime frames. Recording it first gives Crashlytics the Kotlin type, message and stack.
     */
    @OptIn(ExperimentalNativeApi::class)
    private fun reportUncaughtKotlinExceptions(crashReporter: CrashReporter) {
        var previousHook: ((Throwable) -> Unit)? = null
        previousHook = setUnhandledExceptionHook { throwable ->
            crashReporter.log("Uncaught Kotlin exception")
            crashReporter.recordNonFatal(throwable)
            previousHook?.invoke(throwable)
        }
    }

    /** The Kotlin class name of [throwable], for Crashlytics on iOS. */
    fun throwableTypeName(throwable: Throwable): String = throwable::class.simpleName ?: "KotlinException"

    /** The Kotlin stack of [throwable], one frame per entry, for Crashlytics on iOS. */
    fun throwableStackFrames(throwable: Throwable): List<String> =
        throwable.stackTraceToString().lines().map { it.trim() }.filter { it.isNotEmpty() }

    private fun startWith(telemetryModule: Module) {
        if (KoinPlatform.getKoinOrNull() != null) return
        if (!excludeAppDataFromBackup()) {
            Logger.withTag(LogTag).w { "Could not exclude app data from iCloud backup" }
        }
        startKoin { modules(sharedDataModule, sharedUiModule, iosAppModule, telemetryModule) }
    }

    fun mainViewController(): UIViewController =
        ComposeUIViewController {
            PicmorrowApp(appVersion = bundleVersion(), deepLinkRoutes = deepLinkRoutes)
        }

    /** Opens a route such as `task-detail/42`, e.g. when a reminder notification is tapped. */
    fun openRoute(route: String) {
        pendingRoutes.trySend(route)
    }

    /**
     * Opens a Universal Link such as https://shyakdas.github.io/Picmorrow-Photo-Tasks/open/camera (see
     * [WebLinks]). Links that name no screen just bring the app forward.
     */
    fun openWebLink(url: String) {
        WebLinks.routeFor(url)?.let(::openRoute)
    }

    /** userInfo key that reminder notifications store their route under. */
    val notificationRouteKey: String = IosTaskReminderScheduler.RouteKey

    /** userInfo key that reminder notifications store their task id (a string) under. */
    val notificationTaskIdKey: String = IosTaskReminderScheduler.TaskIdKey

    /** Action id of the "Mark as done" button on a reminder notification. */
    val completeTaskActionId: String = IosTaskReminderScheduler.CompleteActionId

    /**
     * Completes a task from its reminder's "Mark as done" button, without opening it, then calls
     * [onDone] (the notification center's completion handler).
     */
    @OptIn(ExperimentalTime::class)
    @Suppress("TooGenericExceptionCaught")
    fun completeTask(taskId: Long, onDone: () -> Unit) {
        val koin = KoinPlatform.getKoin()
        koin.get<CoroutineScope>().launch {
            try {
                koin.get<PhotoTaskListingRepository>().complete(taskId, Clock.System.now().toEpochMilliseconds())
                koin.get<AnalyticsTracker>().run {
                    logEvent(AnalyticsEvent.ReminderMarkedDoneFromNotification)
                    logEvent(AnalyticsEvent.TaskCompleted(source = AnalyticsEvent.Source.Notification))
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(LogTag).e(exception) { "Could not complete task $taskId from its reminder" }
            } finally {
                withContext(Dispatchers.Main) { onDone() }
            }
        }
    }

    private fun bundleVersion(): AppVersion {
        val info = NSBundle.mainBundle.infoDictionary.orEmpty()
        return AppVersion(
            name = info["CFBundleShortVersionString"] as? String ?: "1.0",
            code = (info["CFBundleVersion"] as? String)?.toIntOrNull() ?: 1,
        )
    }
}
