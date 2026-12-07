@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerColors
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.core.common.rememberIs24HourClock
import com.picmorrow.resources.Res
import com.picmorrow.resources.reminder_change_day
import com.picmorrow.resources.reminder_choose_future_time
import com.picmorrow.resources.reminder_pick_day
import com.picmorrow.resources.reminder_pick_time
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
            onChangeDate = { selectedDate = null },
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
    val colors = reminderPickerColors()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(DIALOG_CORNER_RADIUS),
        colors = colors.date,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateSelected(Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date)
                    }
                },
            ) { Text(stringResource(Res.string.reminder_picker_ok), fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.reminder_picker_cancel)) }
        },
    ) {
        DatePicker(
            state = datePickerState,
            colors = colors.date,
            showModeToggle = false,
            title = {
                PickerStepTitle(step = 1, text = stringResource(Res.string.reminder_pick_day), inDatePicker = true)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
@Suppress("LongParameterList") // The chosen day, its zone and the three ways out of the dialog.
private fun ReminderTimePickerDialog(
    date: LocalDate,
    initialTime: LocalTime,
    timeZone: TimeZone,
    onSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
    onChangeDate: () -> Unit,
) {
    val colors = reminderPickerColors()
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = rememberIs24HourClock(),
    )
    var showPastTimeError by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(DIALOG_CORNER_RADIUS),
        containerColor = colors.container,
        title = {
            Column {
                PickerStepTitle(
                    step = 2,
                    text = stringResource(Res.string.reminder_pick_time),
                    inDatePicker = false,
                )
                Spacer(modifier = Modifier.height(12.dp))
                ChosenDayPill(date = date, timeZone = timeZone, onChangeDay = onChangeDate)
            }
        },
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
            ) { Text(stringResource(Res.string.reminder_picker_ok), fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.reminder_picker_cancel)) }
        },
        text = {
            Column {
                TimePicker(state = timePickerState, colors = colors.time)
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

/** A small coral "1/2" step badge next to the dialog's title, so the two dialogs read as one flow. */
@Composable
private fun PickerStepTitle(step: Int, text: String, inDatePicker: Boolean) {
    // The date picker leaves its title unpadded; the alert dialog pads its own.
    Row(
        modifier = if (inDatePicker) {
            Modifier.padding(start = TITLE_START_PADDING, end = 12.dp, top = 16.dp)
        } else {
            Modifier
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(STEP_BADGE_SIZE)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "$step/2", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

/** The day picked in step 1, as a coral pill; tapping it goes back to change the day. */
@OptIn(ExperimentalTime::class)
@Composable
private fun ChosenDayPill(date: LocalDate, timeZone: TimeZone, onChangeDay: () -> Unit) {
    // Noon on that day in the device zone, so formatting can never slip to a neighbouring day.
    val label = remember(date, timeZone) {
        val noon = LocalDateTime(date, LocalTime(NOON_HOUR, 0)).toInstant(timeZone)
        formatDate(noon.toEpochMilliseconds(), AppDateFormat.DayMonthYear)
    }
    val changeDay = stringResource(Res.string.reminder_change_day)
    Surface(
        onClick = onChangeDay,
        modifier = Modifier.semantics {
            onClick(label = changeDay) {
                onChangeDay()
                true
            }
        },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
        }
    }
}

private class ReminderPickerColors(val container: Color, val date: DatePickerColors, val time: TimePickerColors)

/** Coral picker colors on the app's dialog surface, in place of Material's default violet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun reminderPickerColors(): ReminderPickerColors {
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.primary
    val container = scheme.surfaceContainerHigh
    return ReminderPickerColors(
        container = container,
        date = DatePickerDefaults.colors(
            containerColor = container,
            titleContentColor = scheme.onSurface,
            headlineContentColor = scheme.onSurface,
            selectedDayContainerColor = accent,
            selectedDayContentColor = Color.White,
            todayDateBorderColor = accent,
            todayContentColor = accent,
            selectedYearContainerColor = accent,
            selectedYearContentColor = Color.White,
            currentYearContentColor = accent,
            dayInSelectionRangeContainerColor = scheme.primaryContainer,
            dividerColor = scheme.outline,
        ),
        time = TimePickerDefaults.colors(
            clockDialColor = scheme.surfaceVariant,
            clockDialSelectedContentColor = Color.White,
            clockDialContentColor = scheme.onSurface,
            selectorColor = accent,
            containerColor = container,
            periodSelectorSelectedContainerColor = scheme.primaryContainer,
            periodSelectorSelectedContentColor = scheme.onPrimaryContainer,
            periodSelectorContentColor = scheme.onSurfaceVariant,
            periodSelectorBorderColor = scheme.outline,
            timeSelectorSelectedContainerColor = accent,
            timeSelectorSelectedContentColor = Color.White,
            timeSelectorContainerColor = scheme.surfaceVariant,
            timeSelectorContentColor = scheme.onSurface,
        ),
    )
}

private val DIALOG_CORNER_RADIUS = 28.dp
private val TITLE_START_PADDING = 24.dp
private val STEP_BADGE_SIZE = 30.dp
private const val NOON_HOUR = 12

@OptIn(ExperimentalTime::class)
private fun LocalDate.utcStartMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
