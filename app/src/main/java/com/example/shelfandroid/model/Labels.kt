package com.example.shelfandroid.model

fun ReadingStatus.label(): String = when (this) {
    ReadingStatus.WANT_TO_READ -> "Want to read"
    ReadingStatus.READING -> "Reading"
    ReadingStatus.FINISHED -> "Finished"
}

fun SortOrder.label(): String = when (this) {
    SortOrder.TITLE -> "Title"
    SortOrder.AUTHOR -> "Author"
    SortOrder.PROGRESS -> "Progress"
    SortOrder.RATING -> "Rating"
}
