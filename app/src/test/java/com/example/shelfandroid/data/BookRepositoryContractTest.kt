package com.example.shelfandroid.data

import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The promises every BookRepository makes, written once as tests.
 * A class that wants to prove it keeps them extends this one and says how to build itself.
 * Chapter 18 also runs these same promises against the real Room database, on the emulator.
 */
abstract class BookRepositoryContractTest {

    protected abstract fun newRepository(): BookRepository

    private fun book(title: String) = Book(title = title, author = "Someone", totalPages = 100)

    @Test
    fun upsertOfANewBookReturnsItsNewIdAndStoresIt() = runTest {
        val repository = newRepository()

        val id = repository.upsert(book("Dune"))

        assertTrue("a new book gets a real id", id > 0)
        assertEquals("Dune", repository.get(id)?.title)
        assertEquals(id, repository.get(id)?.id)
    }

    @Test
    fun twoNewBooksGetDifferentIds() = runTest {
        val repository = newRepository()

        val first = repository.upsert(book("Dune"))
        val second = repository.upsert(book("Emma"))

        assertNotEquals(first, second)
        assertEquals(2, repository.observeBooks().first().size)
    }

    @Test
    fun upsertOfAnExistingBookReturnsTheSameIdAndReplacesIt() = runTest {
        val repository = newRepository()
        val id = repository.upsert(book("Dune"))

        val returned = repository.upsert(repository.get(id)!!.copy(title = "Dune Messiah"))

        assertEquals("the id must be the book's own id, never -1", id, returned)
        assertEquals("Dune Messiah", repository.get(id)?.title)
        assertEquals("no second row", 1, repository.observeBooks().first().size)
    }

    @Test
    fun getOfAnUnknownIdIsNull() = runTest {
        assertNull(newRepository().get(12345))
    }

    @Test
    fun observeBookOfAnUnknownIdEmitsNull() = runTest {
        assertNull(newRepository().observeBook(12345).first())
    }

    @Test
    fun deleteRemovesTheBookAndLeavesTheOthers() = runTest {
        val repository = newRepository()
        val keep = repository.upsert(book("Emma"))
        val remove = repository.upsert(book("Dune"))

        repository.delete(remove)

        assertNull(repository.get(remove))
        assertEquals(listOf(keep), repository.observeBooks().first().map { it.id })
    }
}
