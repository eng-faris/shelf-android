package com.example.shelfandroid.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookFormTest {

    @Test
    fun validForm_hasNoErrors() {
        val errors = validateBookForm(BookFormInput("Dune", "Frank Herbert", "412"))
        assertFalse(errors.hasErrors)
    }

    @Test
    fun emptyForm_reportsEveryField() {
        val errors = validateBookForm(BookFormInput())
        assertTrue(errors.hasErrors)
        assertEquals("Enter a title", errors.title)
        assertEquals("Enter an author", errors.author)
        assertEquals("Enter the number of pages", errors.totalPages)
    }

    @Test
    fun pages_mustBePositiveAndReasonable() {
        assertEquals("Pages must be more than zero", validateBookForm(BookFormInput("a", "b", "0")).totalPages)
        assertEquals("Pages must be more than zero", validateBookForm(BookFormInput("a", "b", "-5")).totalPages)
        assertEquals("Pages must be 20000 or fewer", validateBookForm(BookFormInput("a", "b", "20001")).totalPages)
        assertEquals("Enter the number of pages", validateBookForm(BookFormInput("a", "b", "12x")).totalPages)
        assertNull(validateBookForm(BookFormInput("a", "b", " 300 ")).totalPages)
    }

    @Test
    fun toBook_trimsTextAndParsesPages() {
        val book = BookFormInput("  Dune ", " Frank Herbert", " 412 ").toBook(id = 7)
        assertEquals(7L, book.id)
        assertEquals("Dune", book.title)
        assertEquals("Frank Herbert", book.author)
        assertEquals(412, book.totalPages)
    }

    @Test
    fun toFormInput_roundTripsABook() {
        val book = Book(id = 1, title = "Dune", author = "Frank Herbert", totalPages = 412)
        assertEquals(BookFormInput("Dune", "Frank Herbert", "412"), book.toFormInput())
    }

    @Test
    fun pages_cannotDropBelowThePagesAlreadyRead() {
        val errors = validateBookForm(BookFormInput("a", "b", "100"), pagesAlreadyRead = 150)
        assertEquals("Pages cannot be fewer than the 150 already read", errors.totalPages)
        assertNull(validateBookForm(BookFormInput("a", "b", "150"), pagesAlreadyRead = 150).totalPages)
    }
}
