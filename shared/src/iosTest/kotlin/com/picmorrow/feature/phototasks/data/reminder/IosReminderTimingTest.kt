package com.picmorrow.feature.phototasks.data.reminder

import kotlin.test.Test
import kotlin.test.assertEquals

class IosReminderTimingTest {
    @Test
    fun identifierMatchesAndroidWorkName() {
        assertEquals("photo-task-reminder-42", reminderIdentifier(42))
    }

    @Test
    fun delayIsSecondsUntilTheReminder() {
        assertEquals(90.5, reminderDelaySeconds(reminderAtMillis = 100_500, nowMillis = 10_000))
    }

    @Test
    fun pastReminderFiresAfterOneSecond() {
        assertEquals(1.0, reminderDelaySeconds(reminderAtMillis = 5_000, nowMillis = 10_000))
    }
}
