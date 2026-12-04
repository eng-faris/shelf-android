package com.example.shelfandroid.data

import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryBookRepositoryTest {

    private fun newBook(title: String) = Book(title = title, author = "Someone", totalPages = 100)

    @Test
    fun upsert_withIdZero_assignsTheNextId() {
        runBlocking {
            val repository = InMemoryBookRepository(sampleBooks())
            val id = repository.upsert(newBook("New one"))
            assertEquals(7L, id)
            assertEquals("New one", repository.get(7)?.title)
        }
    }

    @Test
    fun upsert_withAnExistingId_replacesTheBook() {
        runBlocking {
            val repository = InMemoryBookRepository(sampleBooks())
            val changed = repository.get(1)!!.copy(title = "Dune (2nd copy)")
            repository.upsert(changed)
            assertEquals(6, repository.observeBooks().first().size)
            assertEquals("Dune (2nd copy)", repository.get(1)?.title)
        }
    }

    @Test
    fun delete_removesTheBook() {
        runBlocking {
            val repository = InMemoryBookRepository(sampleBooks())
            repository.delete(3)
            assertNull(repository.get(3))
            assertEquals(5, repository.observeBooks().first().size)
        }
    }

    @Test
    fun observeBook_emitsNullForAMissingBook() {
        runBlocking {
            val repository = InMemoryBookRepository(sampleBooks())
            assertNull(repository.observeBook(99).first())
            assertEquals("Dune", repository.observeBook(1).first()?.title)
        }
    }
}
