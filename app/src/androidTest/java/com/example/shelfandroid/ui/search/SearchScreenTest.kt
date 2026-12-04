package com.example.shelfandroid.ui.search

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.data.remote.SearchResult
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var lastQuery: String? = null
    private var retried = false
    private var clicked: SearchResult? = null

    private val clean = SearchResult("/works/OL1W", "Clean Code", "Robert C. Martin", 2008, 444, "9780132350884")
    private val unknownPages = SearchResult("/works/OL2W", "Old Book", "Someone", null, null, null)

    private fun show(state: SearchUiState, query: String = "") {
        rule.setContent {
            ShelfAndroidTheme {
                SearchScreen(
                    query = query,
                    state = state,
                    onQueryChange = { lastQuery = it },
                    onRetry = { retried = true },
                    onResultClick = { clicked = it },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun idleExplainsHowTheSearchWorks() {
        show(SearchUiState.Idle)

        rule.onNodeWithText("Type at least three letters. The search starts when you stop typing.")
            .assertIsDisplayed()
    }

    @Test
    fun resultsShowTitleAuthorYearAndPages() {
        show(SearchUiState.Results(listOf(clean)))

        rule.onNodeWithText("Clean Code").assertIsDisplayed()
        rule.onNodeWithText("Robert C. Martin").assertIsDisplayed()
        rule.onNodeWithText("2008 · 444 pages").assertIsDisplayed()
    }

    @Test
    fun aMissingPageCountIsSaidPlainly() {
        show(SearchUiState.Results(listOf(unknownPages)))

        rule.onNodeWithText("Pages unknown").assertIsDisplayed()
    }

    @Test
    fun tappingAResultReportsThatResult() {
        show(SearchUiState.Results(listOf(clean, unknownPages)))

        rule.onNodeWithText("Old Book").performClick()

        assertEquals(unknownPages, clicked)
    }

    @Test
    fun noMatchesNamesTheQuery() {
        show(SearchUiState.Empty("zzzz"))

        rule.onNodeWithText("No books found for \"zzzz\".").assertIsDisplayed()
    }

    @Test
    fun anErrorShowsItsMessageAndTryAgainWorks() {
        show(SearchUiState.Error("Could not reach the book service."))

        rule.onNodeWithText("Could not reach the book service.").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()

        assertTrue(retried)
    }

    @Test
    fun typingReportsTheText() {
        show(SearchUiState.Idle)

        rule.onNodeWithText("Title or author").performTextInput("kotlin")

        assertEquals("kotlin", lastQuery)
    }

    @Test
    fun messagesAreAnnouncedByAScreenReaderWhenTheyChange() {
        show(SearchUiState.Empty("zzzz"))

        rule.onNodeWithText("No books found for \"zzzz\".")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }
}
