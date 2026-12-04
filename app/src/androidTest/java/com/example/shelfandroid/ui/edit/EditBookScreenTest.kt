package com.example.shelfandroid.ui.edit

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.model.BookFormInput
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditBookScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var saved: BookFormInput? = null

    private fun show(initial: BookFormInput = BookFormInput()) {
        rule.setContent {
            ShelfAndroidTheme {
                EditBookScreen(
                    heading = "Add a book",
                    initial = initial,
                    pagesAlreadyRead = 0,
                    onSave = { saved = it },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun noErrorsAreShownBeforeTheFirstSave() {
        show()

        rule.onNodeWithText("Enter a title").assertDoesNotExist()
    }

    @Test
    fun savingABlankFormShowsTheErrorsAndDoesNotSave() {
        show()

        rule.onNodeWithText("Save").performClick()

        rule.onNodeWithText("Enter a title").assertIsDisplayed()
        rule.onNodeWithText("Enter an author").assertIsDisplayed()
        rule.onNodeWithText("Enter the number of pages").assertIsDisplayed()
        assertNull(saved)
    }

    @Test
    fun aValidFormIsSavedExactlyAsTyped() {
        show()

        rule.onNodeWithText("Title").performTextInput("Dune")
        rule.onNodeWithText("Author").performTextInput("Frank Herbert")
        rule.onNodeWithText("Number of pages").performTextInput("600")
        rule.onNodeWithText("Save").performClick()

        assertEquals(BookFormInput("Dune", "Frank Herbert", "600"), saved)
    }

    @Test
    fun whatTheReaderTypedSurvivesTheScreenBeingRecreated() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent {
            ShelfAndroidTheme {
                EditBookScreen(
                    heading = "Add a book",
                    initial = BookFormInput(),
                    pagesAlreadyRead = 0,
                    onSave = { saved = it },
                    onBack = {},
                )
            }
        }
        rule.onNodeWithText("Title").performTextInput("Dune")

        // Pretends that the system destroyed the screen (for example a rotation) and rebuilt it.
        restoration.emulateSavedInstanceStateRestore()

        rule.onNodeWithText("Dune").assertIsDisplayed()
    }
}
