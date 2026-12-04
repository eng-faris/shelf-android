package com.example.shelfandroid.model

/**
 * Returns this book with the title, author and page count taken from [input].
 * The reading status is recalculated, because a new page count can change it.
 * Call only after [validateBookForm] reported no errors.
 */
fun Book.applyForm(input: BookFormInput): Book =
    copy(
        title = input.title.trim(),
        author = input.author.trim(),
        totalPages = input.totalPages.trim().toInt(),
    ).withPagesRead(pagesRead)
