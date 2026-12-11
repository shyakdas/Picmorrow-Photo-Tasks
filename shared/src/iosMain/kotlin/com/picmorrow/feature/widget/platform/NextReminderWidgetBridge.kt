package com.picmorrow.feature.widget.platform

import co.touchlab.kermit.Logger
import com.picmorrow.feature.widget.domain.NextReminder
import com.picmorrow.feature.widget.domain.ObserveNextReminderUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.mp.KoinPlatform
import platform.Foundation.NSUserDefaults

/**
 * Hands the next reminder to the WidgetKit extension through the shared App Group defaults, and asks
 * Swift to reload widget timelines when it changes (WidgetCenter has no Objective-C API). Swift calls
 * `NextReminderWidgetBridge.shared.start(onChanged:)` once after PicmorrowIos is started.
 */
object NextReminderWidgetBridge {
    /** App Group shared by the app and the widget extension (Signing & Capabilities > App Groups). */
    const val AppGroup: String = "group.com.picmorrow.app"
    const val TaskIdKey: String = "nextReminder.taskId"
    const val TitleKey: String = "nextReminder.title"
    const val CategoryKey: String = "nextReminder.category"

    /** Seconds since 1970, as Swift's `Date(timeIntervalSince1970:)` expects. */
    const val FireDateKey: String = "nextReminder.fireDate"

    private const val LogTag = "NextReminderWidget"
    private const val MillisPerSecond = 1000.0
    private var job: Job? = null

    fun start(onChanged: () -> Unit) {
        if (job != null) return
        val koin = KoinPlatform.getKoin()
        job = koin.get<CoroutineScope>().launch {
            koin.get<ObserveNextReminderUseCase>()().collect { next ->
                write(next)
                withContext(Dispatchers.Main) { onChanged() }
            }
        }
    }

    private fun write(next: NextReminder?) {
        val defaults = NSUserDefaults(suiteName = AppGroup)
        if (next == null) {
            listOf(TaskIdKey, TitleKey, CategoryKey, FireDateKey).forEach { key -> defaults.removeObjectForKey(key) }
        } else {
            defaults.setObject(next.taskId.toString(), forKey = TaskIdKey)
            defaults.setObject(next.title, forKey = TitleKey)
            defaults.setObject(next.category.name, forKey = CategoryKey)
            defaults.setDouble(next.reminderAtMillis / MillisPerSecond, forKey = FireDateKey)
        }
        Logger.withTag(LogTag).d { "Next reminder for the widget: ${next?.taskId}" }
    }
}
