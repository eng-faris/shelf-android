package com.example.shelfandroid.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class BookSearchRepositoryTest {

    /** An API that does whatever the test tells it to, and counts how often it was asked. */
    private class FakeApi(private val behavior: () -> SearchResponse) : OpenLibraryApi {
        var calls = 0
            private set

        override suspend fun search(query: String, limit: Int, fields: String): SearchResponse {
            calls++
            return behavior()
        }
    }

    private fun httpError(code: Int): HttpException =
        HttpException(Response.error<SearchResponse>(code, "".toResponseBody("text/plain".toMediaType())))

    private val oneBook = SearchResponse(docs = listOf(SearchDocDto(key = "/works/A", title = "Dune")))

    private fun failureOf(api: FakeApi): Throwable? = runBlocking {
        try {
            OpenLibraryBookSearchRepository(api).search("dune")
            null
        } catch (error: Throwable) {
            error
        }
    }

    @Test
    fun aSuccessfulSearchReturnsTheMappedResults() = runBlocking {
        val results = OpenLibraryBookSearchRepository(FakeApi { oneBook }).search("dune")

        assertEquals(listOf("Dune"), results.map { it.title })
    }

    @Test
    fun aNetworkFailureBecomesOffline() {
        val error = failureOf(FakeApi { throw IOException("no route to host") })

        assertTrue(error is SearchException.Offline)
    }

    @Test
    fun http429BecomesTooManyRequests() {
        assertTrue(failureOf(FakeApi { throw httpError(429) }) is SearchException.TooManyRequests)
    }

    @Test
    fun http5xxBecomesServerWithItsCode() {
        val error = failureOf(FakeApi { throw httpError(503) })

        assertEquals(503, (error as SearchException.Server).code)
    }

    @Test
    fun anyOtherHttpErrorBecomesUnexpected() {
        assertTrue(failureOf(FakeApi { throw httpError(404) }) is SearchException.Unexpected)
    }

    @Test
    fun aCancellationIsNeverTurnedIntoASearchError() {
        val error = failureOf(FakeApi { throw CancellationException("stopped") })

        assertTrue(error is CancellationException)
    }

    @Test
    fun theSameQuestionIsAskedOnlyOnce() = runBlocking {
        val api = FakeApi { oneBook }
        val repository = OpenLibraryBookSearchRepository(api)

        repository.search("Dune")
        repository.search("  dune ")

        assertEquals(1, api.calls)
    }

    @Test
    fun aFailedSearchIsNotRemembered() = runBlocking {
        var failing = true
        val api = FakeApi { if (failing) throw IOException("offline") else oneBook }
        val repository = OpenLibraryBookSearchRepository(api)

        try {
            repository.search("dune")
            fail("expected an Offline error")
        } catch (expected: SearchException.Offline) {
            // The connection comes back:
            failing = false
        }

        assertEquals(listOf("Dune"), repository.search("dune").map { it.title })
        assertEquals(2, api.calls)
    }
}
