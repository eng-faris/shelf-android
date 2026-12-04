package com.example.shelfandroid.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReadingProgressTest {

    @Test
    fun progressPercent_atStart_isZero() {
        assertEquals(0, progressPercent(pagesRead = 0, totalPages = 300))
    }

    @Test
    fun progressPercent_inTheMiddle_roundsDown() {
        assertEquals(36, progressPercent(pagesRead = 150, totalPages = 412))
    }

    @Test
    fun progressPercent_atTheEnd_isOneHundred() {
        assertEquals(100, progressPercent(pagesRead = 412, totalPages = 412))
    }

    @Test
    fun progressPercent_withZeroTotal_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            progressPercent(pagesRead = 0, totalPages = 0)
        }
    }

    @Test
    fun progressPercent_withTooManyPagesRead_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            progressPercent(pagesRead = 500, totalPages = 412)
        }
    }

    @Test
    fun progressLabel_coversTheThreeStates() {
        assertEquals("Not started", progressLabel(0))
        assertEquals("Reading", progressLabel(36))
        assertEquals("Finished", progressLabel(100))
    }
}
