package com.example.shelfandroid.data

import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.Flow

/**
 * The single place the rest of the app asks for books and saves them.
 * Screens and view models depend on this interface, never on how it is stored.
 */
interface BookRepository {
    /** Emits the full list again every time any book changes. */
    fun observeBooks(): Flow<List<Book>>

    /** Emits the book with this id, or null when there is none. */
    fun observeBook(id: Long): Flow<Book?>

    suspend fun get(id: Long): Book?

    /** Inserts a book whose id is 0, or replaces the book with the same id. Returns the id. */
    suspend fun upsert(book: Book): Long

    suspend fun delete(id: Long)
}
