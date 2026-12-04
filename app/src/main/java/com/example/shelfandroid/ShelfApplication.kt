package com.example.shelfandroid

import android.app.Application
import android.content.pm.ApplicationInfo
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.shelfandroid.data.local.RoomBookRepository
import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.data.settings.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class ShelfApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var repository: RoomBookRepository

    @Inject
    lateinit var settings: SettingsRepository

    /** Lets WorkManager create workers through Hilt, so they can receive their dependencies. */
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        // In a debug build, report slow or risky work on the main thread to Logcat (tag "StrictMode").
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
        }
        super.onCreate()
        appScope.launch {
            if (!settings.isSampleDataSeeded()) {
                repository.seedIfEmpty(sampleBooks())
                settings.markSampleDataSeeded()
            }
        }
    }
}
