package com.example.shelfandroid.data.backup

import com.example.shelfandroid.data.sampleBooks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatTest {

    @Test
    fun aBackupCanBeReadBack_withEveryBookIntact() {
        val books = sampleBooks()

        val text = BackupFormat.encode(books, createdAtMillis = 1_700_000_000_000L)
        val restored = BackupFormat.decode(text)

        assertEquals(BackupFormat.CURRENT_VERSION, restored.version)
        assertEquals(1_700_000_000_000L, restored.createdAtMillis)
        assertEquals(books, restored.books.map { it.toBook() })
    }

    @Test
    fun theFileSaysWhichVersionOfTheFormatItUses() {
        val text = BackupFormat.encode(emptyList(), createdAtMillis = 0L)

        assertTrue(text.contains("\"version\": 1"))
    }

    @Test
    fun aFileFromANewerAppWithExtraFieldsCanStillBeRead() {
        val text = """
            {"version": 2, "createdAtMillis": 5, "extra": "new in a later version",
             "books": [{"id": 1, "title": "Dune", "author": "Frank Herbert", "totalPages": 412,
                        "pagesRead": 0, "status": "WANT_TO_READ", "colour": "blue"}]}
        """.trimIndent()

        val restored = BackupFormat.decode(text)

        assertEquals(2, restored.version)
        assertEquals("Dune", restored.books.single().toBook().title)
    }
}
