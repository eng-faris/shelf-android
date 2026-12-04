package com.example.shelfandroid.data

import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus

fun sampleBooks(): List<Book> = listOf(
    Book(
        id = 1, title = "Dune", author = "Frank Herbert", totalPages = 412,
        pagesRead = 412, status = ReadingStatus.FINISHED, rating = 5,
    ),
    Book(
        id = 2, title = "The Dispossessed", author = "Ursula K. Le Guin", totalPages = 387,
        pagesRead = 100, status = ReadingStatus.READING, rating = 4,
    ),
    Book(id = 3, title = "Neuromancer", author = "William Gibson", totalPages = 271),
    Book(
        id = 4, title = "Piranesi", author = "Susanna Clarke", totalPages = 272,
        pagesRead = 136, status = ReadingStatus.READING,
    ),
    Book(id = 5, title = "Kindred", author = "Octavia E. Butler", totalPages = 264),
    Book(
        id = 6, title = "Solaris", author = "Stanislaw Lem", totalPages = 204,
        pagesRead = 204, status = ReadingStatus.FINISHED, rating = 4,
    ),
)
