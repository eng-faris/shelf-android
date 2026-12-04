package com.example.shelfandroid.ui.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val toggles = mutableListOf<Boolean>()
    private var backupNowClicked = false

    private fun show(state: SettingsUiState) {
        rule.setContent {
            ShelfAndroidTheme {
                SettingsScreen(
                    state = state,
                    onWeeklyBackupChange = { toggles += it },
                    onBackupNow = { backupNowClicked = true },
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun withNoBackupTheScreenSaysNever() {
        show(SettingsUiState())

        rule.onNodeWithText("Last backup: Never").assertIsDisplayed()
    }

    @Test
    fun tappingTheLabelTurnsTheWeeklyBackupOn() {
        show(SettingsUiState(weeklyBackup = false))

        rule.onNodeWithText("Back up every week").performClick()

        assertEquals(listOf(true), toggles)
    }

    @Test
    fun labelAndSwitchAreOneControlWithTheSwitchRole() {
        show(SettingsUiState(weeklyBackup = true))

        rule.onNode(isToggleable())
            .assertIsOn()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assert(hasText("Back up every week"))
    }

    @Test
    fun theSwitchShowsOffWhenTheBackupIsOff() {
        show(SettingsUiState(weeklyBackup = false))

        rule.onNode(isToggleable()).assertIsOff()
    }

    @Test
    fun backUpNowWorksWhenNothingIsRunning() {
        show(SettingsUiState(backupRunning = false))

        rule.onNodeWithText("Back up now").assertIsEnabled().performClick()

        assertTrue(backupNowClicked)
    }

    @Test
    fun backUpNowIsDisabledWhileABackupRuns() {
        show(SettingsUiState(backupRunning = true))

        rule.onNodeWithText("Backing up...").assertIsNotEnabled()
    }

    @Test
    fun theBackupTitleIsMarkedAsAHeading() {
        show(SettingsUiState())

        rule.onNode(isHeading() and hasText("Backup")).assertExists()
    }
}
