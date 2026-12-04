package com.example.shelfandroid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelfandroid.data.BookRepository
import com.example.shelfandroid.data.settings.SettingsRepository
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.model.applyForm
import com.example.shelfandroid.model.toBook
import com.example.shelfandroid.model.withPagesRead
import com.example.shelfandroid.ui.library.LibraryUiState
import com.example.shelfandroid.ui.library.libraryStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShelfViewModel @Inject constructor(
    private val repository: BookRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val statusFilter = MutableStateFlow<ReadingStatus?>(null)
    private val retryCount = MutableStateFlow(0)

    /** The sort order is no longer held here: it is read from, and saved to, the settings. */
    private val order: Flow<SortOrder> = settings.settings.map { it.sortOrder }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<LibraryUiState> = retryCount
        .flatMapLatest {
            libraryStateFlow(repository.observeBooks(), query, statusFilter, order)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState.Loading,
        )

    fun observeBook(id: Long): Flow<BookLookup> =
        repository.observeBook(id)
            .map { book -> if (book == null) BookLookup.NotFound else BookLookup.Found(book) }
            .onStart { emit(BookLookup.Loading) }

    fun onQueryChange(newQuery: String) { query.value = newQuery }

    fun onStatusFilterChange(newStatus: ReadingStatus?) { statusFilter.value = newStatus }

    fun onOrderChange(newOrder: SortOrder) {
        viewModelScope.launch { settings.setSortOrder(newOrder) }
    }

    fun onRetry() { retryCount.update { it + 1 } }

    fun setPagesRead(id: Long, pages: Int) {
        viewModelScope.launch {
            repository.get(id)?.let { repository.upsert(it.withPagesRead(pages)) }
        }
    }

    fun saveBook(id: Long?, input: BookFormInput) {
        viewModelScope.launch {
            val existing = id?.let { repository.get(it) }
            val book = existing?.applyForm(input) ?: input.toBook(id = 0)
            repository.upsert(book)
        }
    }

    fun deleteBook(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }
}
