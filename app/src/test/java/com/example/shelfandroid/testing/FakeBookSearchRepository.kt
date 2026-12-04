package com.example.shelfandroid.testing

import com.example.shelfandroid.data.remote.BookSearchRepository
import com.example.shelfandroid.data.remote.SearchException
import com.example.shelfandroid.data.remote.SearchResult
import kotlinx.coroutines.delay

/** Answers searches from a script the test controls, and remembers every question it was asked. */
class FakeBookSearchRepository : BookSearchRepository {

    /** Every query received, in order. */
    val queries = mutableListOf<String>()

    /** How long (in virtual milliseconds) the answer to a query takes. */
    var delayFor: (String) -> Long = { 0L }

    /** When not null, every search fails with this. */
    var failure: SearchException? = null

    /** What the search returns when it succeeds. */
    var answer: (String) -> List<SearchResult> = { query -> listOf(result(title = query)) }

    override suspend fun search(query: String): List<SearchResult> {
        queries += query
        val wait = delayFor(query)
        if (wait > 0) delay(wait)
        failure?.let { throw it }
        return answer(query)
    }
}

fun result(title: String, key: String = "/works/$title") = SearchResult(
    key = key,
    title = title,
    author = "Some Author",
    firstPublishYear = 2000,
    pages = 300,
    isbn = null,
)
