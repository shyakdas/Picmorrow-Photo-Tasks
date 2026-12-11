package com.picmorrow.feature.widget.domain

import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * The next reminder, updated whenever open tasks change (saved, edited, completed or deleted). The
 * widgets also refresh on their own schedule, so a reminder that has just passed drops off.
 */
class ObserveNextReminderUseCase(
    private val repository: PhotoTaskListingRepository,
    private val nowMillis: () -> Long = ::currentMillis,
) {
    operator fun invoke(): Flow<NextReminder?> =
        repository.observeActive()
            .map { tasks -> nextReminder(tasks, nowMillis()) }
            .distinctUntilChanged()
}

@OptIn(ExperimentalTime::class)
private fun currentMillis(): Long = Clock.System.now().toEpochMilliseconds()
