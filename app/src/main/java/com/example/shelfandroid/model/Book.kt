package com.example.shelfandroid.model

enum class ReadingStatus { WANT_TO_READ, READING, FINISHED }

data class Book(
    val id: Long = 0,
    val title: String,
    val author: String,
    val totalPages: Int,
    val pagesRead: Int = 0,
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val rating: Int? = null,
    val isbn: String? = null,
) {
    init {
        require(title.isNotBlank()) { "title must not be blank" }
        require(totalPages > 0) { "totalPages must be positive" }
        require(pagesRead in 0..totalPages) { "pagesRead must be between 0 and totalPages" }
        require(rating == null || rating in 1..5) { "rating must be between 1 and 5" }
    }

    val percentRead: Int
        get() = progressPercent(pagesRead, totalPages)
}

/**
 * Returns a copy of this book with a new page count, and the status that goes with it.
 */
fun Book.withPagesRead(newPagesRead: Int): Book {
    val newStatus = when {
        newPagesRead == totalPages -> ReadingStatus.FINISHED
        newPagesRead > 0 -> ReadingStatus.READING
        else -> ReadingStatus.WANT_TO_READ
    }
    return copy(pagesRead = newPagesRead, status = newStatus)
}
