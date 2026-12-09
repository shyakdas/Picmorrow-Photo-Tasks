package com.picmorrow.feature.review.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.picmorrow.feature.review.domain.ReviewHistory
import com.picmorrow.feature.review.domain.ReviewHistoryRepository

/** Keeps the review prompt history in the shared settings DataStore. */
class ReviewHistoryPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : ReviewHistoryRepository {
    override suspend fun recordCompletion(nowMillis: Long): ReviewHistory {
        var history = ReviewHistory()
        dataStore.edit { preferences ->
            val completedTasks = (preferences[CompletedTasksKey] ?: 0) + 1
            val firstCompletion = preferences[FirstCompletionKey] ?: nowMillis
            preferences[CompletedTasksKey] = completedTasks
            preferences[FirstCompletionKey] = firstCompletion
            history = ReviewHistory(completedTasks, firstCompletion, preferences[LastPromptKey])
        }
        return history
    }

    override suspend fun markPrompted(nowMillis: Long) {
        dataStore.edit { preferences -> preferences[LastPromptKey] = nowMillis }
    }

    private companion object {
        val CompletedTasksKey = intPreferencesKey("review_completed_tasks")
        val FirstCompletionKey = longPreferencesKey("review_first_completion_at")
        val LastPromptKey = longPreferencesKey("review_last_prompt_at")
    }
}
