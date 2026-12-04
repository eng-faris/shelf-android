package com.example.shelfandroid.data

import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryBookRepository(initialBooks: List<Book> = emptyList()) : BookRepository {

    private val books = MutableStateFlow(initialBooks)

    override fun observeBooks(): Flow<List<Book>> = books

    override fun observeBook(id: Long): Flow<Book?> =
        books.map { list -> list.firstOrNull { it.id == id } }.distinctUntilChanged()

    override suspend fun get(id: Long): Book? = books.value.firstOrNull { it.id == id }

    override suspend fun upsert(book: Book): Long {
        var savedId = book.id
        books.update { list ->
            val id = if (book.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1L else book.id
            savedId = id
            val saved = book.copy(id = id)
            if (list.any { it.id == id }) {
                list.map { if (it.id == id) saved else it }
            } else {
                list + saved
            }
        }
        return savedId
    }

    override suspend fun delete(id: Long) {
        books.update { list -> list.filterNot { it.id == id } }
    }
}
