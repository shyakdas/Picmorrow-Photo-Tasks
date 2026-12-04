package com.picmorrow.app

import androidx.compose.ui.window.ComposeUIViewController
import co.touchlab.kermit.Logger
import com.picmorrow.PicmorrowApp
import com.picmorrow.core.common.AppVersion
import com.picmorrow.core.common.excludeDocumentsFromBackup
import com.picmorrow.di.sharedDataModule
import com.picmorrow.di.sharedUiModule
import com.picmorrow.feature.phototasks.data.reminder.IosTaskReminderScheduler
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.taskdetails.data.IosTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

/** Entry points the Swift app calls: `PicmorrowIos.shared.start()` and friends. */
object PicmorrowIos {
    private const val LogTag = "PicmorrowIos"
    private val pendingRoutes = Channel<String>(Channel.BUFFERED)
    private val deepLinkRoutes = pendingRoutes.receiveAsFlow()

    private val iosAppModule = module {
        single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
        single<TaskReminderScheduler> { IosTaskReminderScheduler(get(), get()) }
        single<TaskPhotoStorage> { IosTaskPhotoStorage() }
    }

    /** Starts dependency injection. Call once from the app's init, before showing any UI. */
    fun start() {
        if (KoinPlatform.getKoinOrNull() != null) return
        if (!excludeDocumentsFromBackup()) {
            Logger.withTag(LogTag).w { "Could not exclude app data from iCloud backup" }
        }
        startKoin { modules(sharedDataModule, sharedUiModule, iosAppModule) }
    }

    fun mainViewController(): UIViewController =
        ComposeUIViewController {
            PicmorrowApp(appVersion = bundleVersion(), deepLinkRoutes = deepLinkRoutes)
        }

    /** Opens a route such as `task-detail/42`, e.g. when a reminder notification is tapped. */
    fun openRoute(route: String) {
        pendingRoutes.trySend(route)
    }

    /** userInfo key that reminder notifications store their route under. */
    val notificationRouteKey: String = IosTaskReminderScheduler.RouteKey

    private fun bundleVersion(): AppVersion {
        val info = NSBundle.mainBundle.infoDictionary.orEmpty()
        return AppVersion(
            name = info["CFBundleShortVersionString"] as? String ?: "1.0",
            code = (info["CFBundleVersion"] as? String)?.toIntOrNull() ?: 1,
        )
    }
}
