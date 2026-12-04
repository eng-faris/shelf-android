package com.example.shelfandroid.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BookFormApplyTest {

    private val finished = Book(
        id = 1, title = "Dune", author = "Frank Herbert", totalPages = 412,
        pagesRead = 412, status = ReadingStatus.FINISHED, rating = 5,
    )

    @Test
    fun applyForm_changesTheTextAndKeepsTheIdAndRating() {
        val result = finished.applyForm(BookFormInput(" Dune Messiah ", "Frank Herbert", "412"))
        assertEquals("Dune Messiah", result.title)
        assertEquals(1L, result.id)
        assertEquals(5, result.rating)
    }

    @Test
    fun applyForm_withMorePages_returnsAFinishedBookToReading() {
        val result = finished.applyForm(BookFormInput("Dune", "Frank Herbert", "500"))
        assertEquals(ReadingStatus.READING, result.status)
        assertEquals(82, result.percentRead)
    }

    @Test
    fun applyForm_withTheSamePages_keepsTheBookFinished() {
        val result = finished.applyForm(BookFormInput("Dune", "Frank Herbert", "412"))
        assertEquals(ReadingStatus.FINISHED, result.status)
    }
}
