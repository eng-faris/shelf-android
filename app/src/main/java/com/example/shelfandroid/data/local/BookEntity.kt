package com.example.shelfandroid.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    @ColumnInfo(name = "total_pages") val totalPages: Int,
    @ColumnInfo(name = "pages_read") val pagesRead: Int,
    val status: String,
    val rating: Int?,
    val isbn: String?,
)

fun BookEntity.toBook(): Book = Book(
    id = id,
    title = title,
    author = author,
    totalPages = totalPages,
    pagesRead = pagesRead,
    status = ReadingStatus.valueOf(status),
    rating = rating,
    isbn = isbn,
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    totalPages = totalPages,
    pagesRead = pagesRead,
    status = status.name,
    rating = rating,
    isbn = isbn,
)
