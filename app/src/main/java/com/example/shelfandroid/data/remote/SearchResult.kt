package com.example.shelfandroid.data.remote

import com.example.shelfandroid.model.MAX_PAGES

/** What the rest of the app knows about a search result. It has no trace of JSON. */
data class SearchResult(
    val key: String,
    val title: String,
    val author: String,
    val firstPublishYear: Int?,
    /** Null when the catalogue has no usable page count for this book. */
    val pages: Int?,
    val isbn: String?,
)

/** Returns null for a record without a title: there is nothing useful to show. */
fun SearchDocDto.toSearchResult(): SearchResult? {
    if (title.isBlank()) return null
    return SearchResult(
        key = key,
        title = title.trim(),
        author = authorNames.firstOrNull()?.trim().takeUnless { it.isNullOrEmpty() } ?: "Unknown author",
        firstPublishYear = firstPublishYear,
        pages = pages?.takeIf { it in 1..MAX_PAGES },
        isbn = isbn.firstOrNull { it.length == 13 } ?: isbn.firstOrNull(),
    )
}

fun SearchResponse.toSearchResults(): List<SearchResult> = docs.mapNotNull { it.toSearchResult() }
