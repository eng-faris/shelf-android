package com.example.shelfandroid.data.settings

import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.flow.Flow

/**
 * Small pieces of data that do not belong in the books table.
 * Screens and view models depend on this interface, not on DataStore.
 */
interface SettingsRepository {
    /** Emits the current settings, and again every time one of them changes. */
    val settings: Flow<AppSettings>

    suspend fun setSortOrder(order: SortOrder)

    suspend fun setWeeklyBackup(enabled: Boolean)

    suspend fun setLastBackup(millis: Long)

    /** True once the sample books have been added. Never goes back to false. */
    suspend fun isSampleDataSeeded(): Boolean

    suspend fun markSampleDataSeeded()
}
