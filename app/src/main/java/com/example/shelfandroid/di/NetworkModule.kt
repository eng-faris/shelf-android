package com.example.shelfandroid.di

import com.example.shelfandroid.data.remote.BookSearchRepository
import com.example.shelfandroid.data.remote.OpenLibraryApi
import com.example.shelfandroid.data.remote.OpenLibraryBookSearchRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Open Library asks every app to say who it is. Put your own contact address here. */
    private const val USER_AGENT = "ShelfAndroid/1.0 (your-name@example.com)"

    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
        }
        .callTimeout(15, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideOpenLibraryApi(client: OkHttpClient, json: Json): OpenLibraryApi =
        Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(OpenLibraryApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchBindingModule {

    @Binds
    @Singleton
    abstract fun bindBookSearchRepository(impl: OpenLibraryBookSearchRepository): BookSearchRepository
}
