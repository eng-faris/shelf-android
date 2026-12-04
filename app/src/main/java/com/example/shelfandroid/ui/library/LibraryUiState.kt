package com.example.shelfandroid.ui.library

import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.model.filterByStatus
import com.example.shelfandroid.model.search
import com.example.shelfandroid.model.sortedByOrder

sealed interface LibraryUiState {
    data object Loading : LibraryUiState

    data class Error(val message: String) : LibraryUiState

    data class Success(
        val books: List<Book>,
        val totalCount: Int,
        val query: String,
        val statusFilter: ReadingStatus?,
        val order: SortOrder,
    ) : LibraryUiState {
        val isEmptyBecauseOfFilters: Boolean
            get() = books.isEmpty() && totalCount > 0
    }
}

fun libraryState(
    allBooks: List<Book>,
    query: String,
    statusFilter: ReadingStatus?,
    order: SortOrder,
): LibraryUiState.Success = LibraryUiState.Success(
    books = allBooks.filterByStatus(statusFilter).search(query).sortedByOrder(order),
    totalCount = allBooks.size,
    query = query,
    statusFilter = statusFilter,
    order = order,
)
