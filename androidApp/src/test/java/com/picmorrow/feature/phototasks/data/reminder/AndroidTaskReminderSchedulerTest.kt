package com.picmorrow.feature.phototasks.data.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import app.cash.paparazzi.Paparazzi
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

class AndroidTaskReminderSchedulerTest {
    @get:Rule
    val paparazzi = Paparazzi()

    private val context = Mockito.mock(Context::class.java).also {
        Mockito.`when`(it.packageName).thenReturn("com.picmorrow")
    }
    private val alarmManager = Mockito.mock(AlarmManager::class.java)
    private val pendingIntent = Mockito.mock(PendingIntent::class.java)
    private val intents = mutableListOf<Intent>()

    private fun scheduler(sdkInt: Int = Build.VERSION_CODES.UPSIDE_DOWN_CAKE) = AndroidTaskReminderScheduler(
        context = context,
        alarmManager = alarmManager,
        sdkInt = sdkInt,
        pendingIntentFor = { intent ->
            intents += intent
            pendingIntent
        },
    )

    @Test
    fun setsAnExactIdleAlarmWhenExactAlarmsAreAllowed() {
        Mockito.`when`(alarmManager.canScheduleExactAlarms()).thenReturn(true)

        scheduler().schedule(taskId = 7L, reminderAtMillis = ReminderAt)

        Mockito.verify(alarmManager).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)
        Mockito.verify(alarmManager, Mockito.never()).setAndAllowWhileIdle(
            Mockito.anyInt(),
            Mockito.anyLong(),
            Mockito.any(),
        )
        val intent = intents.single()
        assertEquals(TaskReminderAlarmReceiver.ActionDeliver, intent.action)
        assertEquals(7L, intent.getLongExtra(TaskReminderAlarmReceiver.ExtraTaskId, 0L))
        assertEquals(ReminderAt, intent.getLongExtra(TaskReminderAlarmReceiver.ExtraReminderAt, 0L))
        assertEquals(TaskReminderAlarmReceiver::class.java.name, intent.component?.className)
    }

    @Test
    fun fallsBackToAnInexactIdleAlarmWithoutExactAlarmPermission() {
        Mockito.`when`(alarmManager.canScheduleExactAlarms()).thenReturn(false)

        scheduler().schedule(taskId = 7L, reminderAtMillis = ReminderAt)

        Mockito.verify(alarmManager).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)
        Mockito.verify(alarmManager, Mockito.never()).setExactAndAllowWhileIdle(
            Mockito.anyInt(),
            Mockito.anyLong(),
            Mockito.any(),
        )
    }

    @Test
    fun fallsBackToInexactWhenThePermissionIsRevokedMidCall() {
        Mockito.`when`(alarmManager.canScheduleExactAlarms()).thenReturn(true)
        Mockito.doThrow(SecurityException("revoked"))
            .`when`(alarmManager)
            .setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)

        scheduler().schedule(taskId = 7L, reminderAtMillis = ReminderAt)

        Mockito.verify(alarmManager).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)
    }

    @Test
    fun beforeAndroid12AlarmsAreAlwaysExact() {
        scheduler(sdkInt = Build.VERSION_CODES.R).schedule(taskId = 7L, reminderAtMillis = ReminderAt)

        Mockito.verify(alarmManager, Mockito.never()).canScheduleExactAlarms()
        Mockito.verify(alarmManager).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)
    }

    @Test
    fun cancelRemovesTheAlarmForTheSameTask() {
        val scheduler = scheduler()

        scheduler.cancel(taskId = 7L)

        Mockito.verify(alarmManager).cancel(pendingIntent)
        assertEquals(scheduler.alarmIntent(7L, ReminderAt).data, intents.single().data)
    }

    @Test
    fun publicConstructorUsesTheSystemAlarmServiceAndAnImmutableBroadcast() {
        Mockito.`when`(context.applicationContext).thenReturn(context)
        Mockito.`when`(context.getSystemService(AlarmManager::class.java)).thenReturn(alarmManager)
        Mockito.`when`(alarmManager.canScheduleExactAlarms()).thenReturn(true)
        Mockito.mockStatic(PendingIntent::class.java).use { pendingIntents ->
            pendingIntents.`when`<PendingIntent> {
                PendingIntent.getBroadcast(
                    Mockito.eq(context),
                    Mockito.eq(0),
                    Mockito.any(Intent::class.java),
                    Mockito.eq(PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
                )
            }.thenReturn(pendingIntent)

            AndroidTaskReminderScheduler(context).schedule(taskId = 7L, reminderAtMillis = ReminderAt)
        }

        Mockito.verify(alarmManager).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ReminderAt, pendingIntent)
    }

    private companion object {
        const val ReminderAt = 5_000L
    }
}
