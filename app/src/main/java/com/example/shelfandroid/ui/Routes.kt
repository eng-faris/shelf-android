package com.example.shelfandroid.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object LibraryKey : NavKey

@Serializable
data class DetailKey(val bookId: Long) : NavKey

/**
 * [bookId] is null when adding a new book. The three prefill values fill the form of a new book,
 * for example with a search result. They are plain text because a key must be serializable.
 */
@Serializable
data class EditKey(
    val bookId: Long? = null,
    val prefillTitle: String = "",
    val prefillAuthor: String = "",
    val prefillPages: String = "",
) : NavKey

@Serializable
data object SearchKey : NavKey

@Serializable
data object SettingsKey : NavKey
