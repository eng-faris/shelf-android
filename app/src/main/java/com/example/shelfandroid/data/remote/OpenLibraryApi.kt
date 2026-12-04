package com.example.shelfandroid.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/** The fields we ask Open Library to send. Asking for fewer fields makes the answer smaller. */
const val SEARCH_FIELDS =
    "key,title,author_name,first_publish_year,number_of_pages_median,isbn,cover_i"

/** The one Open Library request the app makes. Retrofit writes the code behind it. */
interface OpenLibraryApi {

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int,
        @Query("fields") fields: String,
    ): SearchResponse
}

/** What the server sends. Names and shapes follow the JSON, not our own model. */
@Serializable
data class SearchResponse(
    val numFound: Int = 0,
    val docs: List<SearchDocDto> = emptyList(),
)

@Serializable
data class SearchDocDto(
    val key: String = "",
    val title: String = "",
    @SerialName("author_name") val authorNames: List<String> = emptyList(),
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("number_of_pages_median") val pages: Int? = null,
    val isbn: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null,
)
