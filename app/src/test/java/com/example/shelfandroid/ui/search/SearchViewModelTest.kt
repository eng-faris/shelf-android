package com.example.shelfandroid.ui.search

import com.example.shelfandroid.data.remote.SearchException
import com.example.shelfandroid.testing.FakeBookSearchRepository
import com.example.shelfandroid.testing.MainDispatcherRule
import com.example.shelfandroid.testing.result
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeBookSearchRepository()

    /** Starts listening to the view model and returns the list that fills up with every state. */
    private fun TestScope.collectStates(viewModel: SearchViewModel): List<SearchUiState> {
        val seen = mutableListOf<SearchUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.toList(seen) }
        runCurrent()
        return seen
    }

    /** Moves the virtual clock forward and runs everything that became due. */
    private fun TestScope.pass(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun theStateStartsIdle() = runTest {
        val states = collectStates(SearchViewModel(repository))

        assertEquals(listOf<SearchUiState>(SearchUiState.Idle), states)
    }

    @Test
    fun aQueryShorterThanThreeLettersNeverSearches() = runTest {
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)

        viewModel.onQueryChange("ab")
        pass(5_000)

        assertTrue(repository.queries.isEmpty())
        assertEquals(SearchUiState.Idle, states.last())
    }

    @Test
    fun nothingHappensUntilTheReaderStopsTyping() = runTest {
        val viewModel = SearchViewModel(repository)
        collectStates(viewModel)

        viewModel.onQueryChange("kotlin")
        pass(SEARCH_DEBOUNCE_MS - 1)
        assertTrue("too early", repository.queries.isEmpty())

        pass(1)
        assertEquals(listOf("kotlin"), repository.queries)
    }

    @Test
    fun typingQuicklyAsksTheServerOnlyOnce() = runTest {
        val viewModel = SearchViewModel(repository)
        collectStates(viewModel)

        viewModel.onQueryChange("kot")
        pass(200)
        viewModel.onQueryChange("kotl")
        pass(200)
        viewModel.onQueryChange("kotlin")
        pass(SEARCH_DEBOUNCE_MS)

        assertEquals(listOf("kotlin"), repository.queries)
    }

    @Test
    fun spacesAroundTheQueryAreIgnored() = runTest {
        val viewModel = SearchViewModel(repository)
        collectStates(viewModel)

        viewModel.onQueryChange("  kotlin  ")
        pass(SEARCH_DEBOUNCE_MS)

        assertEquals(listOf("kotlin"), repository.queries)
    }

    @Test
    fun aSuccessfulSearchShowsLoadingThenTheResults() = runTest {
        repository.delayFor = { 1_000L }
        repository.answer = { listOf(result("Kotlin in Action")) }
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)

        viewModel.onQueryChange("kotlin")
        pass(SEARCH_DEBOUNCE_MS)
        assertEquals(SearchUiState.Loading, states.last())

        pass(1_000)
        val last = states.last() as SearchUiState.Results
        assertEquals(listOf("Kotlin in Action"), last.items.map { it.title })
    }

    @Test
    fun noMatchesGivesTheEmptyState() = runTest {
        repository.answer = { emptyList() }
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)

        viewModel.onQueryChange("zzzzzz")
        pass(SEARCH_DEBOUNCE_MS)

        assertEquals(SearchUiState.Empty("zzzzzz"), states.last())
    }

    @Test
    fun aFailureGivesAnErrorStateWithTheMessageOfTheException() = runTest {
        val failure = SearchException.Offline(IOException("no network"))
        repository.failure = failure
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)

        viewModel.onQueryChange("kotlin")
        pass(SEARCH_DEBOUNCE_MS)

        assertEquals(SearchUiState.Error(failure.message!!), states.last())
    }

    @Test
    fun tryAgainSearchesAgainAndCanSucceed() = runTest {
        repository.failure = SearchException.Offline(IOException("no network"))
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)
        viewModel.onQueryChange("kotlin")
        pass(SEARCH_DEBOUNCE_MS)
        assertTrue(states.last() is SearchUiState.Error)

        repository.failure = null
        viewModel.onRetry()
        runCurrent()

        assertEquals(listOf("kotlin", "kotlin"), repository.queries)
        assertTrue(states.last() is SearchUiState.Results)
    }

    @Test
    fun anOldSlowAnswerNeverReplacesANewerOne() = runTest {
        repository.delayFor = { query -> if (query == "slow") 2_000L else 0L }
        val viewModel = SearchViewModel(repository)
        val states = collectStates(viewModel)

        viewModel.onQueryChange("slow")
        pass(SEARCH_DEBOUNCE_MS) // the slow search starts
        viewModel.onQueryChange("fast")
        pass(SEARCH_DEBOUNCE_MS) // the fast search starts, and cancels the slow one
        advanceUntilIdle() // enough time for the slow answer to have arrived, if it had not been cancelled

        val shown = states.filterIsInstance<SearchUiState.Results>().flatMap { it.items }.map { it.title }
        assertFalse("the slow answer must not be shown", "slow" in shown)
        assertEquals(listOf("fast"), (states.last() as SearchUiState.Results).items.map { it.title })
    }
}
