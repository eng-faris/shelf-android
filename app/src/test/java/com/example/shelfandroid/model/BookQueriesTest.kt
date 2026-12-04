package com.example.shelfandroid.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BookQueriesTest {

    private val dune = Book(
        id = 1, title = "Dune", author = "Frank Herbert", totalPages = 412,
        pagesRead = 412, status = ReadingStatus.FINISHED, rating = 5,
    )
    private val dispossessed = Book(
        id = 2, title = "The Dispossessed", author = "Ursula K. Le Guin", totalPages = 387,
        pagesRead = 100, status = ReadingStatus.READING, rating = 4,
    )
    private val neuromancer = Book(
        id = 3, title = "Neuromancer", author = "William Gibson", totalPages = 271,
    )
    private val books = listOf(neuromancer, dune, dispossessed)

    private fun titles(list: List<Book>) = list.map { it.title }

    @Test
    fun filterByStatus_withNull_returnsEverything() {
        assertEquals(3, books.filterByStatus(null).size)
    }

    @Test
    fun filterByStatus_returnsOnlyMatchingBooks() {
        assertEquals(listOf("The Dispossessed"), titles(books.filterByStatus(ReadingStatus.READING)))
    }

    @Test
    fun search_matchesTitleOrAuthor_ignoringCase() {
        assertEquals(listOf("Dune"), titles(books.search("dune")))
        assertEquals(listOf("Neuromancer"), titles(books.search("GIBSON")))
    }

    @Test
    fun search_withBlankQuery_returnsEverything() {
        assertEquals(3, books.search("   ").size)
    }

    @Test
    fun search_withNoMatch_returnsAnEmptyList() {
        assertEquals(emptyList<Book>(), books.search("zzz"))
    }

    @Test
    fun sortedByOrder_title_isAlphabetical() {
        assertEquals(
            listOf("Dune", "Neuromancer", "The Dispossessed"),
            titles(books.sortedByOrder(SortOrder.TITLE)),
        )
    }

    @Test
    fun sortedByOrder_progress_putsTheMostReadFirst() {
        assertEquals(
            listOf("Dune", "The Dispossessed", "Neuromancer"),
            titles(books.sortedByOrder(SortOrder.PROGRESS)),
        )
    }

    @Test
    fun sortedByOrder_rating_putsUnratedBooksLast() {
        assertEquals(
            listOf("Dune", "The Dispossessed", "Neuromancer"),
            titles(books.sortedByOrder(SortOrder.RATING)),
        )
    }
}
