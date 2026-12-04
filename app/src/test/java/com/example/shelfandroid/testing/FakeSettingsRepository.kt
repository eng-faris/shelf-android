package com.example.shelfandroid.testing

import com.example.shelfandroid.data.settings.AppSettings
import com.example.shelfandroid.data.settings.SettingsRepository
import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps the settings in memory, so a test needs no DataStore and no files. */
class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {

    private val current = MutableStateFlow(initial)
    private var seeded = false

    override val settings: Flow<AppSettings> = current

    override suspend fun setSortOrder(order: SortOrder) {
        current.update { it.copy(sortOrder = order) }
    }

    override suspend fun setWeeklyBackup(enabled: Boolean) {
        current.update { it.copy(weeklyBackup = enabled) }
    }

    override suspend fun setLastBackup(millis: Long) {
        current.update { it.copy(lastBackupMillis = millis) }
    }

    override suspend fun isSampleDataSeeded(): Boolean = seeded

    override suspend fun markSampleDataSeeded() {
        seeded = true
    }
}
