package com.example.shelfandroid.data.local

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs on the emulator, against a real SQLite database that lives only in memory.
 * The first six tests are the same promises as BookRepositoryContractTest in src/test.
 */
@RunWith(AndroidJUnit4::class)
class RoomBookRepositoryTest {

    private lateinit var database: ShelfDatabase
    private lateinit var repository: RoomBookRepository

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder<ShelfDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        repository = RoomBookRepository(database.bookDao())
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    private fun book(title: String) = Book(title = title, author = "Someone", totalPages = 100)

    @Test
    fun upsertOfANewBookReturnsItsNewIdAndStoresIt() = runTest {
        val id = repository.upsert(book("Dune"))

        assertTrue("a new book gets a real id", id > 0)
        assertEquals("Dune", repository.get(id)?.title)
        assertEquals(id, repository.get(id)?.id)
    }

    @Test
    fun twoNewBooksGetDifferentIds() = runTest {
        val first = repository.upsert(book("Dune"))
        val second = repository.upsert(book("Emma"))

        assertNotEquals(first, second)
        assertEquals(2, repository.observeBooks().first().size)
    }

    @Test
    fun upsertOfAnExistingBookReturnsTheSameIdAndReplacesIt() = runTest {
        val id = repository.upsert(book("Dune"))

        val returned = repository.upsert(repository.get(id)!!.copy(title = "Dune Messiah"))

        assertEquals("the id must be the book's own id, never -1", id, returned)
        assertEquals("Dune Messiah", repository.get(id)?.title)
        assertEquals("no second row", 1, repository.observeBooks().first().size)
    }

    @Test
    fun getOfAnUnknownIdIsNull() = runTest {
        assertNull(repository.get(12345))
    }

    @Test
    fun observeBookOfAnUnknownIdEmitsNull() = runTest {
        assertNull(repository.observeBook(12345).first())
    }

    @Test
    fun deleteRemovesTheBookAndLeavesTheOthers() = runTest {
        val keep = repository.upsert(book("Emma"))
        val remove = repository.upsert(book("Dune"))

        repository.delete(remove)

        assertNull(repository.get(remove))
        assertEquals(listOf(keep), repository.observeBooks().first().map { it.id })
    }

    @Test
    fun seedIfEmptyAddsTheBooksOnlyTheFirstTime() = runTest {
        repository.seedIfEmpty(listOf(book("Dune"), book("Emma")))
        repository.seedIfEmpty(listOf(book("Ulysses")))

        assertEquals(listOf("Dune", "Emma"), repository.observeBooks().first().map { it.title }.sorted())
    }
}
