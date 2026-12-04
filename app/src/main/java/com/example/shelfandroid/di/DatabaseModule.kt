package com.example.shelfandroid.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.shelfandroid.data.BookRepository
import com.example.shelfandroid.data.local.BookDao
import com.example.shelfandroid.data.local.RoomBookRepository
import com.example.shelfandroid.data.local.ShelfDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShelfDatabase =
        Room.databaseBuilder(context, ShelfDatabase::class.java, "shelf.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun provideBookDao(database: ShelfDatabase): BookDao = database.bookDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: RoomBookRepository): BookRepository
}
