package com.example.shelfandroid.data.backup

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/** Starts and stops backups. View models depend on this interface, not on WorkManager. */
interface BackupScheduler {
    /** Runs one backup as soon as possible. Asking again while one is waiting changes nothing. */
    fun backupNow()

    /** Turns the weekly backup on or off. */
    fun setWeekly(enabled: Boolean)

    /** True while a "back up now" request is waiting or running. */
    fun observeBackupNowRunning(): Flow<Boolean>
}

class WorkManagerBackupScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BackupScheduler {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    override fun backupNow() {
        workManager.enqueueUniqueWork(
            NOW_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            OneTimeWorkRequestBuilder<BackupWorker>().build(),
        )
    }

    override fun setWeekly(enabled: Boolean) {
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<BackupWorker>(7, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            // UPDATE replaces the settings of the existing weekly job without restarting its timer.
            workManager.enqueueUniquePeriodicWork(WEEKLY_WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
        } else {
            workManager.cancelUniqueWork(WEEKLY_WORK_NAME)
        }
    }

    override fun observeBackupNowRunning(): Flow<Boolean> =
        workManager.getWorkInfosForUniqueWorkFlow(NOW_WORK_NAME).map { infos ->
            infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
        }

    private companion object {
        const val NOW_WORK_NAME = "backup-now"
        const val WEEKLY_WORK_NAME = "backup-weekly"
    }
}
