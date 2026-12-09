package com.picmorrow.feature.review.domain

interface ReviewHistoryRepository {
    /** Counts one more completed task and returns the updated history. */
    suspend fun recordCompletion(nowMillis: Long): ReviewHistory

    /** Remembers that the rating sheet was requested. */
    suspend fun markPrompted(nowMillis: Long)
}
