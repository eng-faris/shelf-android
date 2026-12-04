package com.example.shelfandroid.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelfandroid.data.remote.BookSearchRepository
import com.example.shelfandroid.data.remote.SearchException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

const val MIN_QUERY_LENGTH = 3
const val SEARCH_DEBOUNCE_MS = 500L

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: BookSearchRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val retryCount = MutableStateFlow(0)

    /**
     * The search runs by itself when the reader stops typing for [SEARCH_DEBOUNCE_MS]. A newer
     * search cancels the one still running, so an old answer can never replace a newer one.
     */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val state: StateFlow<SearchUiState> = combine(
        _query.debounce(SEARCH_DEBOUNCE_MS).map { it.trim() }.distinctUntilChanged(),
        retryCount,
    ) { text, _ -> text }
        .flatMapLatest { text ->
            if (text.length < MIN_QUERY_LENGTH) flowOf(SearchUiState.Idle) else searchFlow(text)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState.Idle,
        )

    private fun searchFlow(text: String): Flow<SearchUiState> = flow {
        emit(SearchUiState.Loading)
        emit(
            try {
                val results = repository.search(text)
                if (results.isEmpty()) SearchUiState.Empty(text) else SearchUiState.Results(results)
            } catch (error: SearchException) {
                SearchUiState.Error(error.message ?: "Something went wrong with the search.")
            },
        )
    }

    fun onQueryChange(text: String) { _query.value = text }

    fun onRetry() { retryCount.update { it + 1 } }
}
