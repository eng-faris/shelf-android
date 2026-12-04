package com.example.shelfandroid.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [BookEntity::class], version = 1, exportSchema = true)
abstract class ShelfDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}
