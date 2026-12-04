package com.example.shelfandroid.data.backup

import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The shape of a backup file. It is a promise to your future self: a newer version of the app must
 * still be able to read a file written today, so [version] is stored and fields are only added.
 */
@Serializable
data class BackupFile(
    val version: Int = BackupFormat.CURRENT_VERSION,
    val createdAtMillis: Long,
    val books: List<BackupBook>,
)

@Serializable
data class BackupBook(
    val id: Long,
    val title: String,
    val author: String,
    val totalPages: Int,
    val pagesRead: Int,
    val status: String,
    val rating: Int? = null,
    val isbn: String? = null,
)

fun Book.toBackup(): BackupBook = BackupBook(
    id = id, title = title, author = author, totalPages = totalPages,
    pagesRead = pagesRead, status = status.name, rating = rating, isbn = isbn,
)

/** Throws IllegalArgumentException if the stored values break the rules of [Book]. */
fun BackupBook.toBook(): Book = Book(
    id = id, title = title, author = author, totalPages = totalPages,
    pagesRead = pagesRead, status = ReadingStatus.valueOf(status), rating = rating, isbn = isbn,
)

object BackupFormat {
    const val CURRENT_VERSION = 1

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true // A file from a newer app version may have fields we do not know.
    }

    fun encode(books: List<Book>, createdAtMillis: Long): String =
        json.encodeToString(BackupFile.serializer(), BackupFile(CURRENT_VERSION, createdAtMillis, books.map { it.toBackup() }))

    fun decode(text: String): BackupFile = json.decodeFromString(BackupFile.serializer(), text)
}
