package com.example.shelfandroid.ui

import com.example.shelfandroid.model.Book

/** The three things a screen needs to know about a book it was asked to show. */
sealed interface BookLookup {
    data object Loading : BookLookup
    data object NotFound : BookLookup
    data class Found(val book: Book) : BookLookup
}
