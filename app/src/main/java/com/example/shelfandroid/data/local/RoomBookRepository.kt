package com.example.shelfandroid.data.local

import com.example.shelfandroid.data.BookRepository
import com.example.shelfandroid.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomBookRepository @Inject constructor(
    private val dao: BookDao,
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        dao.observeAll().map { rows -> rows.map { it.toBook() } }

    override fun observeBook(id: Long): Flow<Book?> =
        dao.observe(id).map { row -> row?.toBook() }

    override suspend fun get(id: Long): Book? = dao.get(id)?.toBook()

    override suspend fun upsert(book: Book): Long {
        val rowId = dao.upsert(book.toEntity())
        return if (book.id == 0L) rowId else book.id
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    /** Adds [books] only when the table is empty. */
    suspend fun seedIfEmpty(books: List<Book>) {
        if (dao.count() == 0) dao.insertAll(books.map { it.toEntity() })
    }
}
