package com.example.shelfandroid.model

/**
 * Returns the reading progress as a whole-number percentage from 0 to 100.
 */
fun progressPercent(pagesRead: Int, totalPages: Int): Int {
    require(totalPages > 0) { "totalPages must be positive" }
    require(pagesRead in 0..totalPages) { "pagesRead must be between 0 and totalPages" }
    return pagesRead * 100 / totalPages
}

/**
 * Turns a percentage into a short label for the reader.
 */
fun progressLabel(percent: Int): String = when (percent) {
    0 -> "Not started"
    in 1..99 -> "Reading"
    100 -> "Finished"
    else -> throw IllegalArgumentException("percent must be between 0 and 100")
}
