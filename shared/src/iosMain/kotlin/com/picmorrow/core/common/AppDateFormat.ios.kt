package com.picmorrow.core.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.dateWithTimeIntervalSince1970

actual fun formatDate(
    timestampMillis: Long,
    format: AppDateFormat,
): String {
    val formatter = NSDateFormatter().apply {
        locale = NSLocale.currentLocale
        dateFormat = format.pattern
    }
    return formatter.stringFromDate(timestampMillis.toNSDate())
}

@Composable
actual fun rememberTimeFormatter(): (Long) -> String = remember {
    val formatter = NSDateFormatter().apply {
        locale = NSLocale.currentLocale
        dateStyle = NSDateFormatterNoStyle
        timeStyle = NSDateFormatterShortStyle
    }
    val format: (Long) -> String = { millis -> formatter.stringFromDate(millis.toNSDate()) }
    format
}

private fun Long.toNSDate(): NSDate = NSDate.dateWithTimeIntervalSince1970(this / MillisPerSecond)

private const val MillisPerSecond = 1000.0

@Composable
actual fun rememberIs24HourClock(): Boolean = remember {
    val format = NSDateFormatter.dateFormatFromTemplate("j", options = 0u, locale = NSLocale.currentLocale)
    format?.contains("a") != true
}
