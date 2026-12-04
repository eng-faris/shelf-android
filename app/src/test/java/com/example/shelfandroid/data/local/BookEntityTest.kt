package com.example.shelfandroid.data.local

import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookEntityTest {

    @Test
    fun everySampleBook_survivesTheRoundTrip() {
        sampleBooks().forEach { book ->
            assertEquals(book, book.toEntity().toBook())
        }
    }

    @Test
    fun toEntity_storesTheStatusByName() {
        val book = Book(id = 4, title = "Piranesi", author = "Susanna Clarke", totalPages = 272,
            pagesRead = 136, status = ReadingStatus.READING)
        assertEquals("READING", book.toEntity().status)
    }

    @Test
    fun toEntity_keepsMissingRatingAndIsbnAsNull() {
        val entity = Book(title = "Kindred", author = "Octavia E. Butler", totalPages = 264).toEntity()
        assertNull(entity.rating)
        assertNull(entity.isbn)
        assertEquals(0L, entity.id)
    }
}
