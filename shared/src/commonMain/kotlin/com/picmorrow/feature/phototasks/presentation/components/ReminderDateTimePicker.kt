package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.picmorrow.core.common.rememberIs24HourClock
import com.picmorrow.resources.Res
import com.picmorrow.resources.reminder_choose_future_time
import com.picmorrow.resources.reminder_picker_cancel
import com.picmorrow.resources.reminder_picker_ok
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Picks a future reminder time: a date dialog followed by a time dialog.
 * Shared by Android and iOS (Material 3 pickers).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun ReminderDateTimePicker(
    currentReminderMillis: Long?,
    onSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val timeZone = remember { TimeZone.currentSystemDefault() }
    val now = remember { Clock.System.now() }
    val initial = remember(currentReminderMillis) {
        currentReminderMillis
            ?.let(Instant::fromEpochMilliseconds)
            ?.takeIf { it > now }
            ?: (now + 1.hours)
    }
    val initialDateTime = remember(initial) { initial.toLocalDateTime(timeZone) }
    val today = remember(now) { now.toLocalDateTime(timeZone).date }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val date = selectedDate
    if (date == null) {
        ReminderDatePickerDialog(
            initialDate = initialDateTime.date,
            today = today,
            onDateSelected = { selectedDate = it },
            onDismiss = onDismiss,
        )
    } else {
        ReminderTimePickerDialog(
            date = date,
            initialTime = initialDateTime.time,
            timeZone = timeZone,
            onSelected = onSelected,
            onDismiss = onDismiss,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
private fun ReminderDatePickerDialog(
    initialDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.utcStartMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= today.utcStartMillis()

            override fun isSelectableYear(year: Int): Boolean = year >= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date)
                    }
                },
            ) { Text(stringResource(Res.string.reminder_picker_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.reminder_picker_cancel)) }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
private fun ReminderTimePickerDialog(
    date: LocalDate,
    initialTime: LocalTime,
    timeZone: TimeZone,
    onSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = rememberIs24HourClock(),
    )
    var showPastTimeError by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = LocalDateTime(date, LocalTime(timePickerState.hour, timePickerState.minute))
                        .toInstant(timeZone)
                    if (selected > Clock.System.now()) {
                        onSelected(selected.toEpochMilliseconds())
                    } else {
                        showPastTimeError = true
                    }
                },
            ) { Text(stringResource(Res.string.reminder_picker_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.reminder_picker_cancel)) }
        },
        text = {
            Column {
                TimePicker(state = timePickerState)
                if (showPastTimeError) {
                    Text(
                        text = stringResource(Res.string.reminder_choose_future_time),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
    )
}

@OptIn(ExperimentalTime::class)
private fun LocalDate.utcStartMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
