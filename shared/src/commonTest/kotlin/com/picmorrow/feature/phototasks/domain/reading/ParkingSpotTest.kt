package com.picmorrow.feature.phototasks.domain.reading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParkingSpotTest {
    @Test
    fun levelAndBay() {
        val spot = ParkingSpot(level = "3", bay = "B42")

        assertEquals("level 3, B42", spot.title)
        assertEquals("Level 3 · B42", spot.label)
    }

    @Test
    fun levelOnly() {
        val spot = ParkingSpot(level = "2", bay = null)

        assertEquals("level 2", spot.title)
        assertEquals("Level 2", spot.label)
    }

    @Test
    fun bayOnly() {
        val spot = ParkingSpot(level = null, bay = "C14")

        assertEquals("bay C14", spot.title)
        assertEquals("Bay C14", spot.label)
    }

    @Test
    fun mentionedInTitleIgnoresCase() {
        assertTrue(ParkingSpot.isMentionedIn("Parked at level 3, B42", "Level 3 · B42"))
        assertTrue(ParkingSpot.isMentionedIn("Parked at bay C14", "Bay C14"))
        assertFalse(ParkingSpot.isMentionedIn("Find the car", "Level 3 · B42"))
        assertFalse(ParkingSpot.isMentionedIn("Parked at level 3", "Level 3 · B42"))
    }

    @Test
    fun reminderTextAddsTheSpotOnlyWhenMissing() {
        assertEquals("Find the car · Level 3 · B42", ParkingSpot.reminderText("Find the car", "Level 3 · B42"))
        assertEquals("Parked at level 3, B42", ParkingSpot.reminderText("Parked at level 3, B42", "Level 3 · B42"))
        assertEquals("Buy milk", ParkingSpot.reminderText("Buy milk", null))
    }
}
