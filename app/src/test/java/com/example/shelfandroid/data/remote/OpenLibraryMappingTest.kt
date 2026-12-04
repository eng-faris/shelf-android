package com.example.shelfandroid.data.remote

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenLibraryMappingTest {

    private val json = Json { ignoreUnknownKeys = true }

    /** A real answer from Open Library for the search "clean code" (limit 2, our fields). */
    private val realResponse = """
        {"numFound":178,"start":0,"numFoundExact":true,"num_found":178,
         "documentation_url":"https://openlibrary.org/dev/docs/api/search","q":"clean code","offset":null,
         "docs":[
          {"author_name":["Robert C. Martin"],"cover_i":8065615,"first_publish_year":2008,
           "isbn":["3826655486","9782326002272","9788328302341","232600289X","9780132350884","0132350882"],
           "key":"/works/OL17618370W","number_of_pages_median":444,"title":"Clean Code"},
          {"author_name":["Robert C. Martin"],"cover_i":12004890,"first_publish_year":2008,
           "isbn":["9788576082675","8576082675"],
           "key":"/works/OL25308313W","number_of_pages_median":425,
           "title":"Código Limpo. Habilidades Práticas Do Agile Softwar"}]}
    """.trimIndent()

    @Test
    fun theRealAnswerIsParsedAndUnknownFieldsAreIgnored() {
        val response = json.decodeFromString<SearchResponse>(realResponse)

        assertEquals(178, response.numFound)
        assertEquals(2, response.docs.size)
        assertEquals("Clean Code", response.docs[0].title)
        assertEquals(444, response.docs[0].pages)
    }

    @Test
    fun aParsedAnswerBecomesSearchResults() {
        val results = json.decodeFromString<SearchResponse>(realResponse).toSearchResults()

        val first = results[0]
        assertEquals("/works/OL17618370W", first.key)
        assertEquals("Clean Code", first.title)
        assertEquals("Robert C. Martin", first.author)
        assertEquals(2008, first.firstPublishYear)
        assertEquals(444, first.pages)
        // The first 13-digit number in the list, not the first number.
        assertEquals("9782326002272", first.isbn)
        assertEquals("Código Limpo. Habilidades Práticas Do Agile Softwar", results[1].title)
    }

    @Test
    fun aRecordWithOnlyAKeyAndTitleGetsSafeDefaults() {
        val response = json.decodeFromString<SearchResponse>(
            """{"docs":[{"key":"/works/OL1W","title":"Only A Title"}]}""",
        )

        val result = response.toSearchResults().single()

        assertEquals("Unknown author", result.author)
        assertNull(result.pages)
        assertNull(result.firstPublishYear)
        assertNull(result.isbn)
    }

    @Test
    fun recordsWithoutATitleAreDropped() {
        val response = SearchResponse(
            docs = listOf(
                SearchDocDto(key = "/works/A", title = "  "),
                SearchDocDto(key = "/works/B", title = "Kept"),
            ),
        )

        assertEquals(listOf("Kept"), response.toSearchResults().map { it.title })
    }

    @Test
    fun anImpossiblePageCountBecomesUnknown() {
        val zero = SearchDocDto(key = "/works/A", title = "Zero", pages = 0).toSearchResult()
        val huge = SearchDocDto(key = "/works/B", title = "Huge", pages = 99_999).toSearchResult()

        assertNull(zero?.pages)
        assertNull(huge?.pages)
    }
}
