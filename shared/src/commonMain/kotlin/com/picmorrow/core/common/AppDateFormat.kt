package com.picmorrow.core.common

import androidx.compose.runtime.Composable

enum class AppDateFormat(val pattern: String) {
    DayMonth("d MMM"),
    DayMonthYear("d MMM yyyy"),
    MonthDay("MMM d"),
}

/** Formats [timestampMillis] in the device time zone and locale. */
expect fun formatDate(
    timestampMillis: Long,
    format: AppDateFormat,
): String

/** Returns a formatter for times of day that follows the device's 12/24-hour setting. */
@Composable
expect fun rememberTimeFormatter(): (Long) -> String

/** Whether the device shows times in 24-hour format. */
@Composable
expect fun rememberIs24HourClock(): Boolean
