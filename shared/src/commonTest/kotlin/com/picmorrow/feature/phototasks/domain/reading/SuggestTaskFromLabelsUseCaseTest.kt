package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SuggestTaskFromLabelsUseCaseTest {
    private val suggest = SuggestTaskFromLabelsUseCase()

    @Test
    fun mostConfidentLabelBecomesARememberTitle() {
        val suggestion = suggest(listOf(label("Plant", 0.7f), label("Flowerpot", 0.9f)), chosenCategory = null)

        assertEquals("Flowerpot", suggestion?.title)
        assertEquals("", suggestion?.notes)
        assertNull(suggestion?.category)
        assertEquals(SuggestionSource.PhotoContent, suggestion?.source)
    }

    @Test
    fun titleIsPhrasedForTheChosenCategory() {
        val labels = listOf(label("Jacket", 0.8f))

        assertEquals("Buy jacket", suggest(labels, TaskCategory.Buy)?.title)
        assertEquals("Collect jacket", suggest(labels, TaskCategory.Collect)?.title)
        assertEquals("Jacket", suggest(labels, TaskCategory.Remember)?.title)
    }

    @Test
    fun visionIdentifiersReadAsWords() {
        val suggestion = suggest(listOf(label("potted_plant", 0.8f)), TaskCategory.Buy)

        assertEquals("Buy potted plant", suggestion?.title)
    }

    @Test
    fun specificLabelWinsOverABroaderOne() {
        val labels = listOf(label("clothing", 0.95f), label("jacket", 0.7f), label("textile", 0.9f))

        assertEquals("Collect jacket", suggest(labels, TaskCategory.Collect)?.title)
    }

    @Test
    fun broadLabelIsUsedWhenNothingMoreSpecificIsSeen() {
        assertEquals("Furniture", suggest(listOf(label("furniture", 0.8f)), null)?.title)
    }

    @Test
    fun shapesPeopleAndTextAreNeverATitle() {
        val labels = listOf(label("Pattern", 0.9f), label("Selfie", 0.9f), label("Font", 0.9f), label("indoor", 0.9f))

        assertNull(suggest(labels, TaskCategory.Remember))
    }

    @Test
    fun unsureLabelsGiveNoSuggestion() {
        assertNull(suggest(listOf(label("Bicycle", 0.3f)), TaskCategory.Remember))
        assertNull(suggest(emptyList(), TaskCategory.Remember))
    }

    @Test
    fun parkingPhotoWithoutTextGetsNoSuggestion() {
        assertNull(suggest(listOf(label("Car", 0.9f)), TaskCategory.Parking))
    }

    private fun label(name: String, confidence: Float) = PhotoLabel(name, confidence)
}
