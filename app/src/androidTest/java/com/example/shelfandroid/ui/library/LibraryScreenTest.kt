package com.example.shelfandroid.ui.library

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val books = listOf(
        Book(id = 1, title = "Dune", author = "Frank Herbert", totalPages = 600),
        Book(id = 2, title = "Emma", author = "Jane Austen", totalPages = 400),
    )

    private var clickedId: Long? = null
    private var addClicked = false
    private var searchClicked = false
    private var settingsClicked = false
    private var retried = false
    private var lastQuery: String? = null
    private var lastOrder: SortOrder? = null
    private var lastStatus: ReadingStatus? = null

    private fun show(state: LibraryUiState) {
        rule.setContent {
            ShelfAndroidTheme {
                LibraryScreen(
                    state = state,
                    onQueryChange = { lastQuery = it },
                    onStatusFilterChange = { lastStatus = it },
                    onOrderChange = { lastOrder = it },
                    onBookClick = { clickedId = it },
                    onAddClick = { addClicked = true },
                    onSearchClick = { searchClicked = true },
                    onSettingsClick = { settingsClicked = true },
                    onRetry = { retried = true },
                )
            }
        }
    }

    private fun success(list: List<Book> = books, total: Int = list.size) =
        LibraryUiState.Success(list, total, query = "", statusFilter = null, order = SortOrder.TITLE)

    @Test
    fun everyBookIsShownWithItsAuthor() {
        show(success())

        rule.onNodeWithText("Dune").assertIsDisplayed()
        rule.onNodeWithText("Frank Herbert").assertIsDisplayed()
        rule.onNodeWithText("Emma").assertIsDisplayed()
    }

    @Test
    fun tappingABookReportsItsId() {
        show(success())

        rule.onNodeWithText("Emma").performClick()

        assertEquals(2L, clickedId)
    }

    @Test
    fun anEmptyShelfInvitesTheReaderToAddABook() {
        show(success(list = emptyList()))

        rule.onNodeWithText("Your shelf is empty. Tap + to add a book.").assertIsDisplayed()
    }

    @Test
    fun anEmptyResultOfASearchSaysSo() {
        show(success(list = emptyList(), total = 2))

        rule.onNodeWithText("No books match your search.").assertIsDisplayed()
    }

    @Test
    fun loadingShowsAProgressIndicator() {
        show(LibraryUiState.Loading)

        rule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun anErrorShowsItsMessageAndTryAgainWorks() {
        show(LibraryUiState.Error("Could not load your books."))

        rule.onNodeWithText("Could not load your books.").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()

        assertTrue(retried)
    }

    @Test
    fun theAddButtonHasADescriptionAndWorks() {
        show(success())

        rule.onNodeWithContentDescription("Add a book").assertHasClickAction().performClick()

        assertTrue(addClicked)
    }

    @Test
    fun theMoreMenuOpensAndReachesSettingsAndSearch() {
        show(success())

        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText("Settings").performClick()
        assertTrue(settingsClicked)

        rule.onNodeWithContentDescription("More options").performClick()
        rule.onNodeWithText("Find books online").performClick()
        assertTrue(searchClicked)
    }

    @Test
    fun typingInTheSearchFieldReportsTheText() {
        show(success())

        rule.onNodeWithText("Search title or author").performTextInput("dun")

        assertEquals("dun", lastQuery)
    }

    @Test
    fun theSortMenuReportsTheChosenOrder() {
        show(success())

        rule.onNodeWithText("Sort: Title").performClick()
        rule.onNodeWithText("Author").performClick()

        assertEquals(SortOrder.AUTHOR, lastOrder)
    }

    @Test
    fun aStatusChipReportsTheChosenStatus() {
        show(success())

        rule.onNodeWithText("Reading").performClick()

        assertEquals(ReadingStatus.READING, lastStatus)
    }
}
