package com.picmorrow.feature.review.data

import com.picmorrow.feature.review.data.local.ReviewHistoryPreferencesDataSource
import com.picmorrow.feature.review.domain.ReviewHistory
import com.picmorrow.feature.settings.data.InMemoryPreferencesDataStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ReviewHistoryPreferencesDataSourceTest {
    @Test
    fun countsCompletionsAndKeepsTheFirstOne() = runTest {
        val dataSource = ReviewHistoryPreferencesDataSource(InMemoryPreferencesDataStore())

        assertEquals(ReviewHistory(1, 100L, null), dataSource.recordCompletion(nowMillis = 100L))
        assertEquals(ReviewHistory(2, 100L, null), dataSource.recordCompletion(nowMillis = 200L))
    }

    @Test
    fun remembersThePrompt() = runTest {
        val dataSource = ReviewHistoryPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.markPrompted(nowMillis = 500L)

        assertEquals(ReviewHistory(1, 600L, 500L), dataSource.recordCompletion(nowMillis = 600L))
    }
}
