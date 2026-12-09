package com.picmorrow.feature.review.domain

import com.picmorrow.feature.review.domain.ReviewPromptPolicy.MinGapMillis
import com.picmorrow.feature.review.domain.ReviewPromptPolicy.MinUseMillis
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReviewPromptPolicyTest {
    private val start = 1_000_000L

    @Test
    fun asksAfterEnoughTasksOnASecondDay() {
        val history = ReviewHistory(completedTasks = 3, firstCompletionAtMillis = start)

        assertTrue(ReviewPromptPolicy.shouldAsk(history, start + MinUseMillis, minCompletedTasks = 3))
    }

    @Test
    fun waitsForEnoughTasks() {
        val history = ReviewHistory(completedTasks = 2, firstCompletionAtMillis = start)

        assertFalse(ReviewPromptPolicy.shouldAsk(history, start + MinUseMillis, minCompletedTasks = 3))
    }

    @Test
    fun neverAsksOnTheFirstDay() {
        val history = ReviewHistory(completedTasks = 10, firstCompletionAtMillis = start)

        assertFalse(ReviewPromptPolicy.shouldAsk(history, start + MinUseMillis - 1, minCompletedTasks = 3))
    }

    @Test
    fun neverAsksWithoutACompletedTask() {
        assertFalse(ReviewPromptPolicy.shouldAsk(ReviewHistory(), start, minCompletedTasks = 0))
    }

    @Test
    fun waitsFourMonthsBetweenPrompts() {
        val asked = start + MinUseMillis
        val history = ReviewHistory(completedTasks = 9, firstCompletionAtMillis = start, lastPromptAtMillis = asked)

        assertFalse(ReviewPromptPolicy.shouldAsk(history, asked + MinGapMillis - 1, minCompletedTasks = 3))
        assertTrue(ReviewPromptPolicy.shouldAsk(history, asked + MinGapMillis, minCompletedTasks = 3))
    }
}
