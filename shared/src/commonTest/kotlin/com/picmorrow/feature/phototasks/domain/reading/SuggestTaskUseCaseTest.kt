package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SuggestTaskUseCaseTest {
    private val suggest = SuggestTaskUseCase()

    @Test
    fun tallestLineBecomesTitleAndOtherLinesBecomeNotes() {
        val reading = reading(
            line("Collect by 8 Dec", top = 0.6f, height = 0.04f),
            line("PARCEL WAITING", top = 0.2f, height = 0.1f),
            line("Post office, High St", top = 0.4f, height = 0.04f),
        )

        val suggestion = suggest(reading, TaskCategory.Collect)

        assertEquals("Collect parcel waiting", suggestion?.title)
        assertEquals("Post office, High St · Collect by 8 Dec", suggestion?.notes)
    }

    @Test
    fun buyTitleKeepsWordsWithDigits() {
        val reading = reading(line("OAT MILK 1L", top = 0.3f, height = 0.08f))

        val suggestion = suggest(reading, TaskCategory.Buy)

        assertEquals("Buy oat milk 1L", suggestion?.title)
        assertEquals("", suggestion?.notes)
    }

    @Test
    fun parkingFindsLevelAndBay() {
        val reading = reading(
            line("LEVEL 3", top = 0.1f, height = 0.12f),
            line("B42", top = 0.4f, height = 0.2f),
            line("Pay at machine", top = 0.8f, height = 0.03f),
        )

        val suggestion = suggest(reading, TaskCategory.Parking)

        assertEquals("Parked at level 3, B42", suggestion?.title)
    }

    @Test
    fun parkingWithOnlyALevelUsesTheLevel() {
        val reading = reading(line("Floor 2", top = 0.2f, height = 0.1f))

        assertEquals("Parked at level 2", suggest(reading, TaskCategory.Parking)?.title)
    }

    @Test
    fun parkingWithOnlyABayUsesTheBay() {
        val reading = reading(
            line("Visitor parking", top = 0.1f, height = 0.05f),
            line("C17", top = 0.4f, height = 0.2f),
        )

        val suggestion = suggest(reading, TaskCategory.Parking)

        assertEquals("Parked at bay C17", suggestion?.title)
        assertEquals("", suggestion?.notes)
    }

    @Test
    fun parkingWithoutASpotFallsBackToTheHeadline() {
        val reading = reading(line("Riverside car park", top = 0.2f, height = 0.1f))

        assertEquals("Parked at Riverside car park", suggest(reading, TaskCategory.Parking)?.title)
    }

    @Test
    fun numbersOnlyTextStillGivesATitle() {
        val reading = reading(
            line("42", top = 0.2f, height = 0.05f),
            line("1234", top = 0.5f, height = 0.2f),
        )

        val suggestion = suggest(reading, TaskCategory.Collect)

        assertEquals("Collect 1234", suggestion?.title)
        assertEquals("42", suggestion?.notes)
    }

    @Test
    fun extraSpacesAreCollapsedAndNotesAreCappedAtThreeLines() {
        val reading = reading(
            line("Pick   up  keys", top = 0.0f, height = 0.2f),
            line("one", top = 0.3f, height = 0.02f),
            line("two", top = 0.4f, height = 0.02f),
            line("three", top = 0.5f, height = 0.02f),
            line("four", top = 0.6f, height = 0.02f),
        )

        val suggestion = suggest(reading, TaskCategory.Remember)

        assertEquals("Pick up keys", suggestion?.title)
        assertEquals("one · two · three", suggestion?.notes)
    }

    @Test
    fun rememberTitleIsCapitalised() {
        val reading = reading(line("dentist on friday", top = 0.5f, height = 0.05f))

        assertEquals("Dentist on friday", suggest(reading, TaskCategory.Remember)?.title)
    }

    @Test
    fun noUsableTextGivesNoSuggestion() {
        val reading = reading(line("-", top = 0.5f, height = 0.05f))

        assertNull(suggest(reading, TaskCategory.Remember))
    }

    private fun reading(vararg lines: ReadTextLine) = PhotoReading(imageAspectRatio = 0.75f, lines = lines.toList())

    private fun line(text: String, top: Float, height: Float) =
        ReadTextLine(text = text, left = 0.1f, top = top, right = 0.9f, bottom = top + height)
}
