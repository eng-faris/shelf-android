package com.example.shelfandroid.ui.detail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDetailPaneTest {

    @get:Rule
    val rule = createComposeRule()

    private val dune = Book(id = 1, title = "Dune", author = "Frank Herbert", totalPages = 600)

    @Test
    fun withoutAnOnBackThereIsNoBackButton() {
        rule.setContent {
            ShelfAndroidTheme {
                BookDetailScreen(
                    book = dune, onPagesReadChange = {}, onEditClick = {}, onDeleteClick = {}, onBack = null,
                )
            }
        }

        rule.onNodeWithText("Dune").assertIsDisplayed()
        rule.onNodeWithText("Back").assertDoesNotExist()
    }

    @Test
    fun withAnOnBackTheBackButtonIsShown() {
        rule.setContent {
            ShelfAndroidTheme {
                BookDetailScreen(
                    book = dune, onPagesReadChange = {}, onEditClick = {}, onDeleteClick = {}, onBack = {},
                )
            }
        }

        rule.onNodeWithText("Back").assertIsDisplayed()
    }
}
