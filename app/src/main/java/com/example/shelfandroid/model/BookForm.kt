package com.example.shelfandroid.model

data class BookFormInput(
    val title: String = "",
    val author: String = "",
    val totalPages: String = "",
)

data class BookFormErrors(
    val title: String? = null,
    val author: String? = null,
    val totalPages: String? = null,
) {
    val hasErrors: Boolean
        get() = title != null || author != null || totalPages != null
}

const val MAX_PAGES = 20_000

fun validateBookForm(input: BookFormInput, pagesAlreadyRead: Int = 0): BookFormErrors {
    val pages = input.totalPages.trim().toIntOrNull()
    return BookFormErrors(
        title = if (input.title.isBlank()) "Enter a title" else null,
        author = if (input.author.isBlank()) "Enter an author" else null,
        totalPages = when {
            pages == null -> "Enter the number of pages"
            pages <= 0 -> "Pages must be more than zero"
            pages < pagesAlreadyRead -> "Pages cannot be fewer than the $pagesAlreadyRead already read"
            pages > MAX_PAGES -> "Pages must be $MAX_PAGES or fewer"
            else -> null
        },
    )
}

/** Call only after [validateBookForm] reported no errors. */
fun BookFormInput.toBook(id: Long): Book = Book(
    id = id,
    title = title.trim(),
    author = author.trim(),
    totalPages = totalPages.trim().toInt(),
)

fun Book.toFormInput(): BookFormInput = BookFormInput(
    title = title,
    author = author,
    totalPages = totalPages.toString(),
)
