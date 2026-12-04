package com.example.shelfandroid.ui.detail

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.model.Book
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookDetailScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val emma = Book(
        id = 2, title = "Emma", author = "Jane Austen", totalPages = 400,
        pagesRead = 150, status = ReadingStatus.READING,
    )

    private var editClicked = false
    private var deleteClicked = false

    private fun show(book: Book?) {
        rule.setContent {
            ShelfAndroidTheme {
                BookDetailScreen(
                    book = book,
                    onPagesReadChange = {},
                    onEditClick = { editClicked = true },
                    onDeleteClick = { deleteClicked = true },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun theDetailsOfTheBookAreShown() {
        show(emma)

        rule.onNodeWithText("Emma").assertIsDisplayed()
        rule.onNodeWithText("Jane Austen").assertIsDisplayed()
        rule.onNodeWithText("Status: Reading").assertIsDisplayed()
        rule.onNodeWithText("Pages: 150 of 400 (37%)").assertIsDisplayed()
    }

    @Test
    fun theSliderHasANameAndSaysHowFarTheReaderIs() {
        show(emma)

        rule.onNodeWithContentDescription("Pages read")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "150 of 400 pages"))
    }

    @Test
    fun editAndDeleteReportTheirClicks() {
        show(emma)

        rule.onNodeWithText("Edit").performClick()
        rule.onNodeWithText("Delete").performClick()

        assertTrue(editClicked)
        assertTrue(deleteClicked)
    }

    @Test
    fun aBookThatNoLongerExistsSaysSo() {
        show(null)

        rule.onNodeWithText("This book no longer exists.").assertIsDisplayed()
    }
}
