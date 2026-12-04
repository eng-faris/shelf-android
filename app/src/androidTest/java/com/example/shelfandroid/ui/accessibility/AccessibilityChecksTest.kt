package com.example.shelfandroid.ui.accessibility

import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.example.shelfandroid.data.remote.SearchResult
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.ui.detail.BookDetailScreen
import com.example.shelfandroid.ui.edit.EditBookScreen
import com.example.shelfandroid.ui.library.LibraryScreen
import com.example.shelfandroid.ui.library.LibraryUiState
import com.example.shelfandroid.ui.search.SearchScreen
import com.example.shelfandroid.ui.search.SearchUiState
import com.example.shelfandroid.ui.settings.SettingsScreen
import com.example.shelfandroid.ui.settings.SettingsUiState
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Runs the Android Accessibility Test Framework (the engine of Google's Accessibility Scanner)
 * on every screen. It looks for things like a clickable item with no label, a touch target
 * that is too small, or text with too little contrast. It needs Android 14 (API 34) or newer.
 */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 34)
class AccessibilityChecksTest {

    @get:Rule
    val rule = createComposeRule()

    private val books = listOf(
        Book(id = 1, title = "Dune", author = "Frank Herbert", totalPages = 600),
        Book(id = 2, title = "Emma", author = "Jane Austen", totalPages = 400, pagesRead = 100),
    )

    private fun check() {
        rule.enableAccessibilityChecks()
        rule.onRoot().tryPerformAccessibilityChecks()
    }

    @Test
    fun libraryScreen() {
        rule.setContent {
            ShelfAndroidTheme {
                LibraryScreen(
                    state = LibraryUiState.Success(books, books.size, "", null, SortOrder.TITLE),
                    onQueryChange = {}, onStatusFilterChange = {}, onOrderChange = {},
                    onBookClick = {}, onAddClick = {}, onSearchClick = {}, onSettingsClick = {}, onRetry = {},
                )
            }
        }
        check()
    }

    @Test
    fun detailScreen() {
        rule.setContent {
            ShelfAndroidTheme {
                BookDetailScreen(
                    book = books[1],
                    onPagesReadChange = {}, onEditClick = {}, onDeleteClick = {}, onBack = {},
                )
            }
        }
        check()
    }

    @Test
    fun editScreen() {
        rule.setContent {
            ShelfAndroidTheme {
                EditBookScreen(
                    heading = "Add a book", initial = BookFormInput(), pagesAlreadyRead = 0,
                    onSave = {}, onBack = {},
                )
            }
        }
        check()
    }

    @Test
    fun searchScreen() {
        rule.setContent {
            ShelfAndroidTheme {
                SearchScreen(
                    query = "clean",
                    state = SearchUiState.Results(
                        listOf(SearchResult("/works/OL1W", "Clean Code", "Robert C. Martin", 2008, 444, null)),
                    ),
                    onQueryChange = {}, onRetry = {}, onResultClick = {}, onBack = {},
                )
            }
        }
        check()
    }

    @Test
    fun settingsScreen() {
        rule.setContent {
            ShelfAndroidTheme {
                SettingsScreen(
                    state = SettingsUiState(weeklyBackup = true, lastBackupMillis = 1_700_000_000_000L),
                    onWeeklyBackupChange = {}, onBackupNow = {}, onBack = {},
                )
            }
        }
        check()
    }
}
