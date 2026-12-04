package com.example.shelfandroid.ui.adaptive

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TwoPaneTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun bothPanesAreShown() {
        rule.setContent {
            ShelfAndroidTheme { TwoPane(first = { Text("Left") }, second = { Text("Right") }) }
        }

        rule.onNodeWithText("Left").assertIsDisplayed()
        rule.onNodeWithText("Right").assertIsDisplayed()
    }

    @Test
    fun theFirstPaneIsOnTheLeftOfTheSecond() {
        rule.setContent {
            ShelfAndroidTheme { TwoPane(first = { Text("Left") }, second = { Text("Right") }) }
        }

        val left = rule.onNodeWithText("Left").getUnclippedBoundsInRoot()
        val right = rule.onNodeWithText("Right").getUnclippedBoundsInRoot()
        assertTrue("Left must end before Right begins", left.right <= right.left)
        assertTrue(left.left >= 0.dp)
    }

    @Test
    fun theEmptyPaneInvitesTheReaderToPickABook() {
        rule.setContent { ShelfAndroidTheme { NoBookSelected() } }

        rule.onNodeWithText("Select a book to see its details.").assertIsDisplayed()
    }
}
