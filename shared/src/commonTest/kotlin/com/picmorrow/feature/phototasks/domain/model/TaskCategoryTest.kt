package com.picmorrow.feature.phototasks.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class TaskCategoryTest {
    @Test
    fun namesStayCompatibleWithStoredTasks() {
        assertEquals(listOf("Parking", "Buy", "Collect", "Remember"), TaskCategory.entries.map { it.name })
    }

    @Test
    fun parsesStoredNames() {
        TaskCategory.entries.forEach { category -> assertEquals(category, TaskCategory.fromName(category.name)) }
    }

    @Test
    fun unknownNameFallsBackToRemember() {
        assertEquals(TaskCategory.Remember, TaskCategory.fromName("Errand"))
    }
}
