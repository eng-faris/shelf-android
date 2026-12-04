package com.example.shelfandroid.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private object Keys {
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SAMPLE_DATA_SEEDED = booleanPreferencesKey("sample_data_seeded")
        val WEEKLY_BACKUP = booleanPreferencesKey("weekly_backup")
        val LAST_BACKUP = longPreferencesKey("last_backup_millis")
    }

    /** A read error on the file is treated as "nothing saved yet". Any other error is not hidden. */
    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val settings: Flow<AppSettings> = preferences.map { prefs ->
        AppSettings(
            sortOrder = prefs[Keys.SORT_ORDER].toSortOrder(),
            weeklyBackup = prefs[Keys.WEEKLY_BACKUP] ?: false,
            lastBackupMillis = prefs[Keys.LAST_BACKUP],
        )
    }

    override suspend fun setSortOrder(order: SortOrder) {
        dataStore.edit { prefs -> prefs[Keys.SORT_ORDER] = order.name }
    }

    override suspend fun setWeeklyBackup(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.WEEKLY_BACKUP] = enabled }
    }

    override suspend fun setLastBackup(millis: Long) {
        dataStore.edit { prefs -> prefs[Keys.LAST_BACKUP] = millis }
    }

    override suspend fun isSampleDataSeeded(): Boolean =
        preferences.first()[Keys.SAMPLE_DATA_SEEDED] ?: false

    override suspend fun markSampleDataSeeded() {
        dataStore.edit { prefs -> prefs[Keys.SAMPLE_DATA_SEEDED] = true }
    }
}

/** An unknown or missing name (for example from an older version of the app) means the default. */
internal fun String?.toSortOrder(): SortOrder =
    SortOrder.entries.firstOrNull { it.name == this } ?: SortOrder.TITLE
