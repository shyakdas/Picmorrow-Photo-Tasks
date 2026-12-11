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
        assertEquals("Level 3 · B42", suggestion?.parkingSpot)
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
    fun numbersOnlyTextGivesNoSuggestion() {
        val reading = reading(
            line("42", top = 0.2f, height = 0.05f),
            line("1234", top = 0.5f, height = 0.2f),
        )

        assertNull(suggest(reading, TaskCategory.Collect))
    }

    @Test
    fun laptopTextWithoutCluesIsNotTreatedAsParking() {
        // A laptop's model sticker: "S50" looks like a parking bay but nothing says parking.
        val reading = reading(
            line("S50", top = 0.3f, height = 0.2f),
            line("Intel Core i5", top = 0.6f, height = 0.05f),
        )

        val suggestion = suggest(reading, chosenCategory = null)

        assertEquals("Intel Core i5", suggestion?.title)
        assertEquals("S50", suggestion?.notes)
        assertNull(suggestion?.category)
    }

    @Test
    fun parkingSpotWithoutAnyWordsStillGivesATitle() {
        val reading = reading(
            line("P2", top = 0.1f, height = 0.1f),
            line("B42", top = 0.4f, height = 0.2f),
        )

        val suggestion = suggest(reading, TaskCategory.Parking)

        assertEquals("Parked at level 2, B42", suggestion?.title)
        assertEquals("P2", suggestion?.notes)
    }

    @Test
    fun aLoneCodeWithoutWordsGivesNoSuggestion() {
        assertNull(suggest(reading(line("S50", top = 0.3f, height = 0.2f)), chosenCategory = null))
    }

    @Test
    fun parkingSignIsDetectedWhenNoCategoryWasChosen() {
        val reading = reading(
            line("LEVEL 3", top = 0.1f, height = 0.12f),
            line("B42", top = 0.4f, height = 0.2f),
        )

        val suggestion = suggest(reading, chosenCategory = null)

        assertEquals(TaskCategory.Parking, suggestion?.category)
        assertEquals("Parked at level 3, B42", suggestion?.title)
    }

    @Test
    fun priceTagIsDetectedAsBuy() {
        val reading = reading(
            line("Oat milk", top = 0.2f, height = 0.1f),
            line("MRP ₹ 120", top = 0.5f, height = 0.05f),
        )

        val suggestion = suggest(reading, chosenCategory = null)

        assertEquals(TaskCategory.Buy, suggestion?.category)
        assertEquals("Buy Oat milk", suggestion?.title)
    }

    @Test
    fun parcelNoticeIsDetectedAsCollect() {
        val reading = reading(
            line("Your parcel is ready for pickup", top = 0.2f, height = 0.1f),
            line("Locker 12", top = 0.5f, height = 0.05f),
        )

        assertEquals(TaskCategory.Collect, suggest(reading, chosenCategory = null)?.category)
    }

    @Test
    fun chosenCategoryPhrasesTheTitleEvenWhenTextSuggestsAnother() {
        val reading = reading(line("Oat milk", top = 0.2f, height = 0.1f), line("₹ 120", top = 0.5f, height = 0.05f))

        val suggestion = suggest(reading, TaskCategory.Remember)

        assertEquals("Oat milk", suggestion?.title)
        assertEquals(TaskCategory.Buy, suggestion?.category)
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
    fun shortHindiWordWithVowelSignsBecomesTheTitle() {
        val reading = reading(line("दूध", top = 0.3f, height = 0.1f))

        assertEquals("Buy दूध", suggest(reading, TaskCategory.Buy)?.title)
    }

    @Test
    fun hindiPriceWordsPointToBuy() {
        val reading = reading(
            line("चाय पत्ती", top = 0.2f, height = 0.1f),
            line("कीमत रु. 120", top = 0.5f, height = 0.04f),
        )

        val suggestion = suggest(reading, chosenCategory = null)

        assertEquals(TaskCategory.Buy, suggestion?.category)
        assertEquals("Buy चाय पत्ती", suggestion?.title)
    }

    @Test
    fun hindiParcelWordsPointToCollect() {
        val reading = reading(line("आपका पार्सल डाकघर में है", top = 0.3f, height = 0.06f))

        assertEquals(TaskCategory.Collect, suggest(reading, chosenCategory = null)?.category)
    }

    @Test
    fun hindiParkingSignPointsToParking() {
        val reading = reading(line("पार्किंग", top = 0.1f, height = 0.1f), line("B12", top = 0.4f, height = 0.2f))

        val suggestion = suggest(reading, chosenCategory = null)

        assertEquals(TaskCategory.Parking, suggestion?.category)
        assertEquals("Parked at bay B12", suggestion?.title)
        assertEquals("Bay B12", suggestion?.parkingSpot)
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
