package com.picmorrow.feature.phototasks.presentation.common.model

import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhotoTaskCategoryTest {
    @Test
    fun categoryNamesRemainCompatibleWithStoredTasks() {
        assertEquals(
            listOf("Parking", "Buy", "Collect", "Remember"),
            PhotoTaskCategory.entries.map(PhotoTaskCategory::name),
        )
    }

    @Test
    fun everyDomainCategoryHasMatchingUiCategory() {
        TaskCategory.entries.forEach { category ->
            val ui = PhotoTaskCategory.of(category)
            assertEquals(category, ui.taskCategory)
            assertEquals(category.name, ui.name)
        }
    }

    @Test
    fun fromNameParsesRouteArgumentsAndRejectsUnknownValues() {
        assertEquals(PhotoTaskCategory.Buy, PhotoTaskCategory.fromName("Buy"))
        assertNull(PhotoTaskCategory.fromName("Errand"))
        assertNull(PhotoTaskCategory.fromName(null))
    }
}
