package com.example.shelfandroid.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BookTest {

    private fun sampleBook() = Book(title = "Dune", author = "Frank Herbert", totalPages = 412)

    @Test
    fun newBook_startsOnTheWishList() {
        val book = sampleBook()
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
        assertEquals(0, book.percentRead)
    }

    @Test
    fun book_withBlankTitle_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            Book(title = "   ", author = "Nobody", totalPages = 100)
        }
    }

    @Test
    fun book_withRatingOutOfRange_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            sampleBook().copy(rating = 6)
        }
    }

    @Test
    fun withPagesRead_inTheMiddle_marksTheBookAsReading() {
        val book = sampleBook().withPagesRead(150)
        assertEquals(ReadingStatus.READING, book.status)
        assertEquals(36, book.percentRead)
    }

    @Test
    fun withPagesRead_atTheEnd_marksTheBookAsFinished() {
        val book = sampleBook().withPagesRead(412)
        assertEquals(ReadingStatus.FINISHED, book.status)
        assertEquals(100, book.percentRead)
    }

    @Test
    fun withPagesRead_backToZero_returnsToTheWishList() {
        val book = sampleBook().withPagesRead(150).withPagesRead(0)
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
    }

    @Test
    fun withPagesRead_beyondTheTotal_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            sampleBook().withPagesRead(413)
        }
    }
}
