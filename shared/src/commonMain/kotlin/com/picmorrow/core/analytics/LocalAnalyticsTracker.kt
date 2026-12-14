package com.picmorrow.core.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The app's [AnalyticsTracker] for UI that has no ViewModel of its own (bottom sheets, link rows).
 * The navigation host provides the real one; previews and screenshot tests get [NoOpAnalyticsTracker].
 */
val LocalAnalyticsTracker = staticCompositionLocalOf<AnalyticsTracker> { NoOpAnalyticsTracker }

/** Logs [AnalyticsEvent.SheetOpened] once each time the sheet enters the composition. */
@Composable
fun LogSheetOpened(sheet: AnalyticsEvent.Sheet) {
    val analytics = LocalAnalyticsTracker.current
    LaunchedEffect(sheet) { analytics.logEvent(AnalyticsEvent.SheetOpened(sheet)) }
}
