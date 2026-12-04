package com.example.shelfandroid.ui.settings

import com.example.shelfandroid.testing.FakeBackupScheduler
import com.example.shelfandroid.testing.FakeSettingsRepository
import com.example.shelfandroid.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val settings = FakeSettingsRepository()
    private val scheduler = FakeBackupScheduler()

    private fun TestScope.collectStates(viewModel: SettingsViewModel): List<SettingsUiState> {
        val seen = mutableListOf<SettingsUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.toList(seen) }
        runCurrent()
        return seen
    }

    @Test
    fun theScreenStartsWithTheBackupOffAndNoDate() = runTest {
        val states = collectStates(SettingsViewModel(settings, scheduler))

        assertEquals(SettingsUiState(weeklyBackup = false, lastBackupMillis = null, backupRunning = false), states.last())
    }

    @Test
    fun turningTheWeeklyBackupOnSavesTheChoiceAndSchedulesTheWork() = runTest {
        val viewModel = SettingsViewModel(settings, scheduler)
        val states = collectStates(viewModel)

        viewModel.onWeeklyBackupChange(true)
        runCurrent()

        assertTrue(settings.settings.first().weeklyBackup)
        assertEquals(listOf(true), scheduler.weeklyCalls)
        assertTrue(states.last().weeklyBackup)
    }

    @Test
    fun turningItOffCancelsTheWork() = runTest {
        val viewModel = SettingsViewModel(settings, scheduler)
        collectStates(viewModel)

        viewModel.onWeeklyBackupChange(true)
        viewModel.onWeeklyBackupChange(false)
        runCurrent()

        assertEquals(listOf(true, false), scheduler.weeklyCalls)
        assertFalse(settings.settings.first().weeklyBackup)
    }

    @Test
    fun backUpNowAsksTheScheduler() = runTest {
        val viewModel = SettingsViewModel(settings, scheduler)

        viewModel.onBackupNow()

        assertEquals(1, scheduler.backupNowCalls)
    }

    @Test
    fun theRunningFlagFollowsTheScheduler() = runTest {
        val states = collectStates(SettingsViewModel(settings, scheduler))
        assertFalse(states.last().backupRunning)

        scheduler.running.value = true
        runCurrent()
        assertTrue(states.last().backupRunning)

        scheduler.running.value = false
        runCurrent()
        assertFalse(states.last().backupRunning)
    }

    @Test
    fun theDateOfTheLastBackupIsShown() = runTest {
        val states = collectStates(SettingsViewModel(settings, scheduler))

        settings.setLastBackup(1_700_000_000_000L)
        runCurrent()

        assertEquals(1_700_000_000_000L, states.last().lastBackupMillis)
    }
}
