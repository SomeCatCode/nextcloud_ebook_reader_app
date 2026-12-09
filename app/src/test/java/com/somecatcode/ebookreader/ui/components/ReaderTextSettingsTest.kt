package com.somecatcode.ebookreader.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ReaderTextSettingsTest {
    @Test
    fun settingWithBookValueStartsBelowZero() {
        assertEquals(-1, PARAGRAPH_SPACING.first)
        // negative = the value of the book
        assertEquals(-1, PARAGRAPH_SPACING.positionOf(-1.0))
        assertEquals(-1.0, PARAGRAPH_SPACING.valueOf(-1f), 0.0)
        assertEquals(0.0, PARAGRAPH_SPACING.valueOf(0f), 0.0)
        assertEquals(0.6, PARAGRAPH_SPACING.valueOf(3f), 0.0)
        assertEquals(3, PARAGRAPH_SPACING.positionOf(0.6))
        assertEquals(2.0, PARAGRAPH_SPACING.valueOf(99f), 0.0)
        assertEquals(10, PARAGRAPH_SPACING.positionOf(99.0))
        assertEquals(1.5, TEXT_INDENT.valueOf(3.2f), 0.0)
    }

    @Test
    fun settingWithoutBookValueStartsAtZero() {
        assertEquals(0, WORD_SPACING.first)
        assertEquals(0.0, WORD_SPACING.valueOf(-1f), 0.0)
        assertEquals(0, WORD_SPACING.positionOf(-1.0))
        assertEquals(0.5, LETTER_SPACING.valueOf(1f), 0.0)
        assertEquals(3.0, LETTER_SPACING.valueOf(6f), 0.0)
    }

    @Test
    fun sliderValuesStayInTheirRange() {
        assertEquals(1.7, lineHeightOf(1.74f), 0.0)
        assertEquals(LINE_HEIGHT_MAX, lineHeightOf(9f), 0.0)
        assertEquals(SIDE_MARGIN_MIN, sideMarginOf(0f))
        assertEquals(12, sideMarginOf(12.4f))
    }

    @Test
    fun onlyHexColoursAreParsed() {
        READER_TEXT_COLORS.forEach { assertNotNull(it, parseReaderColor(it)) }
        assertNull(parseReaderColor(""))
        assertNull(parseReaderColor("red"))
        assertNull(parseReaderColor("#fff"))
    }
}
