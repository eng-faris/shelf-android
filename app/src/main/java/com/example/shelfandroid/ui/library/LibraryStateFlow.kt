package com.example.shelfandroid.ui.library

import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart

/**
 * Turns the stream of books and the user's three choices into a stream of screen states.
 * It starts with [LibraryUiState.Loading] and turns any failure into [LibraryUiState.Error].
 */
fun libraryStateFlow(
    books: Flow<List<Book>>,
    query: Flow<String>,
    statusFilter: Flow<ReadingStatus?>,
    order: Flow<SortOrder>,
): Flow<LibraryUiState> =
    combine(books, query, statusFilter, order) { allBooks, text, status, sort ->
        libraryState(allBooks, text, status, sort) as LibraryUiState
    }
        .onStart { emit(LibraryUiState.Loading) }
        .catch { error -> emit(LibraryUiState.Error(error.message ?: "Something went wrong")) }
