package com.example.shelfandroid.ui.library

import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryStateFlowTest {

    @Test
    fun libraryStateFlow_startsWithLoadingThenShowsTheBooks() {
        runBlocking {
            val states = libraryStateFlow(
                books = flowOf(sampleBooks()),
                query = flowOf("dune"),
                statusFilter = flowOf(null),
                order = flowOf(SortOrder.TITLE),
            ).toList()

            assertEquals(2, states.size)
            assertEquals(LibraryUiState.Loading, states[0])
            val success = states[1] as LibraryUiState.Success
            assertEquals(listOf("Dune"), success.books.map { it.title })
        }
    }

    @Test
    fun libraryStateFlow_turnsAFailureIntoAnErrorState() {
        runBlocking {
            val states = libraryStateFlow(
                books = flow { throw IllegalStateException("disk is full") },
                query = flowOf(""),
                statusFilter = flowOf(null),
                order = flowOf(SortOrder.TITLE),
            ).toList()

            assertEquals(LibraryUiState.Loading, states.first())
            assertEquals(LibraryUiState.Error("disk is full"), states.last())
        }
    }

    @Test
    fun libraryStateFlow_emitsAgainWhenTheBooksChange() {
        runBlocking {
            val states = libraryStateFlow(
                books = flow {
                    emit(sampleBooks().take(2))
                    emit(sampleBooks())
                },
                query = flowOf(""),
                statusFilter = flowOf(null),
                order = flowOf(SortOrder.TITLE),
            ).toList()

            val counts = states.filterIsInstance<LibraryUiState.Success>().map { it.books.size }
            assertEquals(listOf(2, 6), counts)
            assertTrue(states.first() is LibraryUiState.Loading)
        }
    }
}
