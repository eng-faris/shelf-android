package com.example.shelfandroid.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.shelfandroid.model.SortOrder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreSettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    /** Runs [block] with a repository on a real DataStore file in a temporary folder. */
    private fun withRepository(
        block: suspend (SettingsRepository, DataStore<Preferences>) -> Unit,
    ) {
        val scope = CoroutineScope(Job())
        try {
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) {
                File(folder.root, "settings.preferences_pb")
            }
            runBlocking { block(DataStoreSettingsRepository(dataStore), dataStore) }
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun settings_areTheDefaultsWhenNothingWasSaved() = withRepository { repository, _ ->
        assertEquals(AppSettings(), repository.settings.first())
    }

    @Test
    fun setSortOrder_isReadBack() = withRepository { repository, _ ->
        repository.setSortOrder(SortOrder.AUTHOR)
        assertEquals(SortOrder.AUTHOR, repository.settings.first().sortOrder)
    }

    @Test
    fun sampleDataFlag_startsFalseAndStaysTrueOnceSet() = withRepository { repository, _ ->
        assertFalse(repository.isSampleDataSeeded())
        repository.markSampleDataSeeded()
        assertTrue(repository.isSampleDataSeeded())
    }

    @Test
    fun anUnknownSavedSortOrder_fallsBackToTheDefault() = withRepository { repository, dataStore ->
        dataStore.edit { it[stringPreferencesKey("sort_order")] = "NO_SUCH_ORDER" }
        assertEquals(SortOrder.TITLE, repository.settings.first().sortOrder)
    }

    @Test
    fun weeklyBackupAndLastBackup_areSavedAndReadBack() = withRepository { repository, _ ->
        assertFalse(repository.settings.first().weeklyBackup)
        assertEquals(null, repository.settings.first().lastBackupMillis)

        repository.setWeeklyBackup(true)
        repository.setLastBackup(1_700_000_000_000L)

        val settings = repository.settings.first()
        assertTrue(settings.weeklyBackup)
        assertEquals(1_700_000_000_000L, settings.lastBackupMillis)
    }

    @Test
    fun changingOneSettingKeepsTheOthers() = withRepository { repository, _ ->
        repository.setSortOrder(SortOrder.RATING)
        repository.setWeeklyBackup(true)

        val settings = repository.settings.first()
        assertEquals(SortOrder.RATING, settings.sortOrder)
        assertTrue(settings.weeklyBackup)
    }
}
