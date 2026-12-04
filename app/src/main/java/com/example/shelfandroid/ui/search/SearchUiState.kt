package com.example.shelfandroid.ui.search

import com.example.shelfandroid.data.remote.SearchResult

/** Everything the search screen can be showing. Exactly one at a time. */
sealed interface SearchUiState {
    /** Nothing searched yet. */
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data class Results(val items: List<SearchResult>) : SearchUiState

    /** The search worked and found nothing for [query]. */
    data class Empty(val query: String) : SearchUiState

    data class Error(val message: String) : SearchUiState
}
