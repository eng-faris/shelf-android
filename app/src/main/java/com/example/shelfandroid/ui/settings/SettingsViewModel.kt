package com.example.shelfandroid.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelfandroid.data.backup.BackupScheduler
import com.example.shelfandroid.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val weeklyBackup: Boolean = false,
    val lastBackupMillis: Long? = null,
    val backupRunning: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val scheduler: BackupScheduler,
) : ViewModel() {

    val state: StateFlow<SettingsUiState> = combine(
        settings.settings,
        scheduler.observeBackupNowRunning(),
    ) { saved, running ->
        SettingsUiState(
            weeklyBackup = saved.weeklyBackup,
            lastBackupMillis = saved.lastBackupMillis,
            backupRunning = running,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onWeeklyBackupChange(enabled: Boolean) {
        viewModelScope.launch { settings.setWeeklyBackup(enabled) }
        scheduler.setWeekly(enabled)
    }

    fun onBackupNow() = scheduler.backupNow()
}
