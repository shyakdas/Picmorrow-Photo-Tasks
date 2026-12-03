package com.picmorrow.core.common

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

actual fun formatDate(
    timestampMillis: Long,
    format: AppDateFormat,
): String = formatDate(timestampMillis, format, ZoneId.systemDefault(), Locale.getDefault())

fun formatDate(
    timestampMillis: Long,
    format: AppDateFormat,
    zoneId: ZoneId,
    locale: Locale,
): String = DateTimeFormatter.ofPattern(format.pattern, locale)
    .format(Instant.ofEpochMilli(timestampMillis).atZone(zoneId))

@Composable
actual fun rememberTimeFormatter(): (Long) -> String {
    val context = LocalContext.current
    return remember(context) {
        val formatter = DateFormat.getTimeFormat(context)
        val format: (Long) -> String = { millis -> formatter.format(Date(millis)) }
        format
    }
}

@Composable
actual fun rememberIs24HourClock(): Boolean {
    val context = LocalContext.current
    return remember(context) { DateFormat.is24HourFormat(context) }
}
