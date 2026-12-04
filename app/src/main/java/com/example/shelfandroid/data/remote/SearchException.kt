package com.example.shelfandroid.data.remote

/**
 * The ways a search can fail, each with a message a reader can act on.
 * The rest of the app never sees IOException, HttpException or SerializationException.
 */
sealed class SearchException(message: String, cause: Throwable) : Exception(message, cause) {

    /** No connection, a timeout, or the server could not be reached at all. */
    class Offline(cause: Throwable) :
        SearchException("Could not reach the book service. Check your connection and try again.", cause)

    /** HTTP 429: we asked too often. */
    class TooManyRequests(cause: Throwable) :
        SearchException("The book service is busy. Wait a moment and try again.", cause)

    /** HTTP 5xx: the problem is on the server's side. */
    class Server(val code: Int, cause: Throwable) :
        SearchException("The book service had a problem (code $code). Try again later.", cause)

    /** Anything else: a bad request, or an answer we could not read. */
    class Unexpected(cause: Throwable) :
        SearchException("Something went wrong with the search. Try again.", cause)
}
