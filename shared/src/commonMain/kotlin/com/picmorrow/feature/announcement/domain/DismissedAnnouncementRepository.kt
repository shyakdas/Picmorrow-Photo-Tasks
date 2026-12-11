package com.picmorrow.feature.announcement.domain

import kotlinx.coroutines.flow.Flow

/** Remembers the last announcement the user closed, so it stays hidden on later launches. */
interface DismissedAnnouncementRepository {
    val dismissedId: Flow<String?>

    suspend fun dismiss(id: String)
}
