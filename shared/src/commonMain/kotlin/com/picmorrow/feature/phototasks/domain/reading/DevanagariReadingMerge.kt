package com.picmorrow.feature.phototasks.domain.reading

/**
 * Combines what the Latin and the Devanagari text recognizers read in the same photo, so a label in
 * Hindi, Marathi or Nepali is read in its own script while English text next to it is kept.
 *
 * When the Devanagari reading holds no Devanagari letters, the Latin reading is returned unchanged, so
 * an English photo reads exactly as it did before. Otherwise every Devanagari line is kept, plus each
 * Latin line that sits clear of them (the Latin recognizer's guess at Devanagari text overlaps the
 * Devanagari line it misread, and is dropped).
 */
fun mergeDevanagariLines(latin: List<ReadTextLine>, devanagari: List<ReadTextLine>): List<ReadTextLine> {
    val devanagariLines = devanagari.filter { line -> line.text.count(::isDevanagariLetter) >= MIN_DEVANAGARI_LETTERS }
    if (devanagariLines.isEmpty()) return latin
    val latinLines = latin.filter { line -> devanagariLines.none { it.overlaps(line) } }
    return (devanagariLines + latinLines).sortedBy { it.top }
}

/** True for letters and vowel signs of the Devanagari blocks (U+0900 to U+097F, U+A8E0 to U+A8FF). */
fun isDevanagariLetter(char: Char): Boolean {
    val inBlock = char in DevanagariBlock || char in DevanagariExtendedBlock
    return inBlock && char !in DevanagariDigits && char !in DevanagariPunctuation
}

/** Whether the two boxes share more than half of the smaller box's area. */
private fun ReadTextLine.overlaps(other: ReadTextLine): Boolean {
    val width = minOf(right, other.right) - maxOf(left, other.left)
    val height = minOf(bottom, other.bottom) - maxOf(top, other.top)
    if (width <= 0f || height <= 0f) return false
    val smallerArea = minOf(area(), other.area())
    return smallerArea > 0f && width * height > smallerArea * OVERLAP_SHARE
}

private fun ReadTextLine.area(): Float = (right - left) * (bottom - top)

private const val MIN_DEVANAGARI_LETTERS = 2
private const val OVERLAP_SHARE = 0.5f
private val DevanagariBlock = 'ऀ'..'ॿ'
private val DevanagariExtendedBlock = '꣠'..'ꣿ'
private val DevanagariDigits = '०'..'९'
private val DevanagariPunctuation = '।'..'॥'
