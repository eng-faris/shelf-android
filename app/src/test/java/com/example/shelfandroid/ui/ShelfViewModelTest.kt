package com.example.shelfandroid.ui

import com.example.shelfandroid.data.InMemoryBookRepository
import com.example.shelfandroid.data.settings.AppSettings
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.testing.FakeSettingsRepository
import com.example.shelfandroid.testing.MainDispatcherRule
import com.example.shelfandroid.ui.library.LibraryUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShelfViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val dune = Book(id = 1, title = "Dune", author = "Frank Herbert", totalPages = 600)
    private val emma = Book(
        id = 2, title = "Emma", author = "Jane Austen", totalPages = 400,
        pagesRead = 100, status = ReadingStatus.READING,
    )
    private val ulysses = Book(
        id = 3, title = "Ulysses", author = "James Joyce", totalPages = 700,
        pagesRead = 700, status = ReadingStatus.FINISHED,
    )

    private val repository = InMemoryBookRepository(listOf(ulysses, dune, emma))
    private val settings = FakeSettingsRepository()

    private fun viewModel() = ShelfViewModel(repository, settings)

    private fun TestScope.collectStates(viewModel: ShelfViewModel): List<LibraryUiState> {
        val seen = mutableListOf<LibraryUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.toList(seen) }
        runCurrent()
        return seen
    }

    private fun List<LibraryUiState>.lastSuccess() = last() as LibraryUiState.Success

    @Test
    fun theLibraryShowsAllBooksSortedByTitle() = runTest {
        val states = collectStates(viewModel())

        assertEquals(listOf("Dune", "Emma", "Ulysses"), states.lastSuccess().books.map { it.title })
        assertEquals(3, states.lastSuccess().totalCount)
    }

    @Test
    fun searchingNarrowsTheList() = runTest {
        val viewModel = viewModel()
        val states = collectStates(viewModel)

        viewModel.onQueryChange("emm")
        runCurrent()

        assertEquals(listOf("Emma"), states.lastSuccess().books.map { it.title })
        assertEquals(3, states.lastSuccess().totalCount)
    }

    @Test
    fun theStatusFilterKeepsOnlyThatStatus() = runTest {
        val viewModel = viewModel()
        val states = collectStates(viewModel)

        viewModel.onStatusFilterChange(ReadingStatus.FINISHED)
        runCurrent()

        assertEquals(listOf("Ulysses"), states.lastSuccess().books.map { it.title })
    }

    @Test
    fun changingTheOrderIsSavedInTheSettingsAndReordersTheList() = runTest {
        val viewModel = viewModel()
        val states = collectStates(viewModel)

        viewModel.onOrderChange(SortOrder.AUTHOR)
        runCurrent()

        assertEquals(SortOrder.AUTHOR, settings.settings.first().sortOrder)
        // Authors in alphabetical order: Frank Herbert, James Joyce, Jane Austen.
        assertEquals(listOf("Dune", "Ulysses", "Emma"), states.lastSuccess().books.map { it.title })
    }

    @Test
    fun theSavedOrderIsUsedWhenTheScreenOpens() = runTest {
        val savedSettings = FakeSettingsRepository(AppSettings(sortOrder = SortOrder.PROGRESS))
        val states = collectStates(ShelfViewModel(repository, savedSettings))

        assertEquals(SortOrder.PROGRESS, states.lastSuccess().order)
    }

    @Test
    fun savingANewBookAddsItWithAFreshId() = runTest {
        val viewModel = viewModel()

        viewModel.saveBook(id = null, input = BookFormInput("  Persuasion ", "Jane Austen", "250"))
        advanceUntilIdle()

        val saved = repository.observeBooks().first().single { it.title == "Persuasion" }
        assertTrue(saved.id > 3)
        assertEquals(250, saved.totalPages)
        assertEquals(ReadingStatus.WANT_TO_READ, saved.status)
    }

    @Test
    fun editingABookKeepsItsProgressAndRecalculatesTheStatus() = runTest {
        val viewModel = viewModel()

        // Emma had 100 of 400 pages. With 100 pages in total she is now finished.
        viewModel.saveBook(id = 2, input = BookFormInput("Emma", "Jane Austen", "100"))
        advanceUntilIdle()

        val emmaNow = repository.get(2)!!
        assertEquals(100, emmaNow.pagesRead)
        assertEquals(ReadingStatus.FINISHED, emmaNow.status)
        assertEquals(3, repository.observeBooks().first().size)
    }

    @Test
    fun settingThePagesReadUpdatesTheStatus() = runTest {
        val viewModel = viewModel()

        viewModel.setPagesRead(id = 1, pages = 600)
        advanceUntilIdle()

        assertEquals(ReadingStatus.FINISHED, repository.get(1)!!.status)
    }

    @Test
    fun deletingABookRemovesIt() = runTest {
        val viewModel = viewModel()

        viewModel.deleteBook(2)
        advanceUntilIdle()

        assertNull(repository.get(2))
        assertEquals(2, repository.observeBooks().first().size)
    }

    @Test
    fun lookingUpAnExistingBookEmitsLoadingThenFound() = runTest {
        val lookups = viewModel().observeBook(1).take(2).toList()

        assertEquals(BookLookup.Loading, lookups[0])
        assertEquals(BookLookup.Found(dune), lookups[1])
    }

    @Test
    fun lookingUpAnUnknownBookEmitsLoadingThenNotFound() = runTest {
        val lookups = viewModel().observeBook(99).take(2).toList()

        assertEquals(listOf(BookLookup.Loading, BookLookup.NotFound), lookups)
    }
}
