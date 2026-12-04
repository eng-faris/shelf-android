package com.example.shelfandroid.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/** Looks books up online. The screens depend on this interface, never on Retrofit. */
interface BookSearchRepository {
    /** @throws SearchException when the search fails. */
    suspend fun search(query: String): List<SearchResult>
}

class OpenLibraryBookSearchRepository @Inject constructor(
    private val api: OpenLibraryApi,
) : BookSearchRepository {

    /**
     * The last answers of this run of the app, newest last. Asking the same question twice does
     * not ask the server twice. It is not saved to disk: closing the app empties it.
     */
    private val cache = object : LinkedHashMap<String, List<SearchResult>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<SearchResult>>) =
            size > MAX_CACHED_QUERIES
    }

    override suspend fun search(query: String): List<SearchResult> {
        val key = query.trim().lowercase()
        synchronized(cache) { cache[key] }?.let { return it }

        val results = try {
            api.search(query = query.trim(), limit = 20, fields = SEARCH_FIELDS).toSearchResults()
        } catch (cancelled: CancellationException) {
            throw cancelled // Never turn a cancellation into an error: the caller asked to stop.
        } catch (io: IOException) {
            throw SearchException.Offline(io)
        } catch (http: HttpException) {
            throw when (val code = http.code()) {
                429 -> SearchException.TooManyRequests(http)
                in 500..599 -> SearchException.Server(code, http)
                else -> SearchException.Unexpected(http)
            }
        } catch (bad: SerializationException) {
            throw SearchException.Unexpected(bad)
        }

        synchronized(cache) { cache[key] = results }
        return results
    }

    private companion object {
        const val MAX_CACHED_QUERIES = 20
    }
}
