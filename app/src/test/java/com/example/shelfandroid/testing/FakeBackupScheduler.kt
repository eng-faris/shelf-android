package com.example.shelfandroid.testing

import com.example.shelfandroid.data.backup.BackupScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Records what the view model asked for. Nothing is scheduled. */
class FakeBackupScheduler : BackupScheduler {

    var backupNowCalls = 0
        private set

    /** Every value passed to [setWeekly], in order. */
    val weeklyCalls = mutableListOf<Boolean>()

    /** A test changes this to pretend a backup started or finished. */
    val running = MutableStateFlow(false)

    override fun backupNow() {
        backupNowCalls++
    }

    override fun setWeekly(enabled: Boolean) {
        weeklyCalls += enabled
    }

    override fun observeBackupNowRunning(): Flow<Boolean> = running
}
