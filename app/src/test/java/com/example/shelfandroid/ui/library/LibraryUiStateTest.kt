package com.example.shelfandroid.ui.library

import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryUiStateTest {

    private val books = sampleBooks()

    @Test
    fun libraryState_withNoFilters_keepsEveryBookSortedByTitle() {
        val state = libraryState(books, "", null, SortOrder.TITLE)
        assertEquals(6, state.books.size)
        assertEquals("Dune", state.books.first().title)
        assertFalse(state.isEmptyBecauseOfFilters)
    }

    @Test
    fun libraryState_combinesStatusFilterAndSearch() {
        val state = libraryState(books, "ur", ReadingStatus.READING, SortOrder.TITLE)
        assertEquals(listOf("The Dispossessed"), state.books.map { it.title })
        assertEquals(6, state.totalCount)
    }

    @Test
    fun libraryState_reportsWhenFiltersHideEverything() {
        val state = libraryState(books, "zzz", null, SortOrder.TITLE)
        assertTrue(state.isEmptyBecauseOfFilters)
    }

    @Test
    fun libraryState_forAnEmptyLibrary_isNotBlamedOnFilters() {
        val state = libraryState(emptyList(), "", null, SortOrder.TITLE)
        assertFalse(state.isEmptyBecauseOfFilters)
    }
}
