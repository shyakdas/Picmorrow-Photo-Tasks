package com.picmorrow.feature.phototasks.domain.reading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DevanagariReadingMergeTest {
    @Test
    fun englishPhotoKeepsTheLatinReadingUnchanged() {
        val latin = listOf(line("OAT MILK 1L", top = 0.3f), line("MRP 189", top = 0.5f))
        val devanagari = listOf(line("OAT MILK 1L", top = 0.3f), line("189", top = 0.5f))

        assertEquals(latin, mergeDevanagariLines(latin, devanagari))
    }

    @Test
    fun hindiLinesReplaceTheLatinGuessesAtTheSamePlace() {
        val latin = listOf(line("qzr", top = 0.2f), line("Best before 12/27", top = 0.6f))
        val devanagari = listOf(line("दूध", top = 0.2f), line("8est bef0re", top = 0.6f))

        val merged = mergeDevanagariLines(latin, devanagari)

        assertEquals(listOf("दूध", "Best before 12/27"), merged.map { it.text })
    }

    @Test
    fun mergedLinesAreInReadingOrder() {
        val latin = listOf(line("Pickup point", top = 0.1f))
        val devanagari = listOf(line("पार्सल तैयार है", top = 0.4f))

        val merged = mergeDevanagariLines(latin, devanagari)

        assertEquals(listOf("Pickup point", "पार्सल तैयार है"), merged.map { it.text })
    }

    @Test
    fun devanagariDigitsAloneDoNotCountAsHindiText() {
        val latin = listOf(line("Gate 4", top = 0.3f))

        assertEquals(latin, mergeDevanagariLines(latin, listOf(line("४२", top = 0.3f))))
    }

    @Test
    fun devanagariLettersAreRecognised() {
        assertTrue(isDevanagariLetter('क'))
        assertTrue(isDevanagariLetter('ू'))
        assertFalse(isDevanagariLetter('४'))
        assertFalse(isDevanagariLetter('।'))
        assertFalse(isDevanagariLetter('k'))
    }

    private fun line(text: String, top: Float) =
        ReadTextLine(text = text, left = 0.1f, top = top, right = 0.9f, bottom = top + 0.08f)
}
