package com.example.shelfandroid.model

enum class SortOrder { TITLE, AUTHOR, PROGRESS, RATING }

fun List<Book>.filterByStatus(status: ReadingStatus?): List<Book> =
    if (status == null) this else filter { it.status == status }

fun List<Book>.search(query: String): List<Book> {
    val text = query.trim()
    if (text.isEmpty()) return this
    return filter {
        it.title.contains(text, ignoreCase = true) ||
            it.author.contains(text, ignoreCase = true)
    }
}

fun List<Book>.sortedByOrder(order: SortOrder): List<Book> = when (order) {
    SortOrder.TITLE -> sortedBy { it.title.lowercase() }
    SortOrder.AUTHOR -> sortedWith(
        compareBy<Book> { it.author.lowercase() }.thenBy { it.title.lowercase() },
    )
    SortOrder.PROGRESS -> sortedWith(
        compareByDescending<Book> { it.percentRead }.thenBy { it.title.lowercase() },
    )
    SortOrder.RATING -> sortedWith(
        compareByDescending<Book> { it.rating ?: 0 }.thenBy { it.title.lowercase() },
    )
}
