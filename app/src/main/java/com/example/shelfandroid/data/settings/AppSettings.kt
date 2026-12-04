package com.example.shelfandroid.data.settings

import com.example.shelfandroid.model.SortOrder

/** The choices the user makes once and expects the app to remember. */
data class AppSettings(
    val sortOrder: SortOrder = SortOrder.TITLE,
    val weeklyBackup: Boolean = false,
    /** When the last backup finished, in milliseconds since 1970. Null if there never was one. */
    val lastBackupMillis: Long? = null,
)
