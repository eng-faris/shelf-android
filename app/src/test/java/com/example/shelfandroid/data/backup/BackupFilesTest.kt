package com.example.shelfandroid.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BackupFilesTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val start = 1_700_000_000_000L
    private val oneMinute = 60_000L

    @Test
    fun write_createsTheFolderAndTheFile() {
        val files = BackupFiles(File(folder.root, "backups"))

        val written = files.write("""{"a":1}""", start)

        assertTrue(written.exists())
        assertEquals("""{"a":1}""", written.readText())
        assertEquals(listOf(written), files.list())
    }

    @Test
    fun write_keepsOnlyTheNewestBackups() {
        val files = BackupFiles(File(folder.root, "backups"), keep = 3)

        val written = (0 until 5).map { files.write("backup $it", start + it * oneMinute) }

        assertEquals(written.takeLast(3).map { it.name }, files.list().map { it.name })
        assertEquals(listOf("backup 2", "backup 3", "backup 4"), files.list().map { it.readText() })
    }

    @Test
    fun write_leavesNoTemporaryFileBehind() {
        val directory = File(folder.root, "backups")

        BackupFiles(directory).write("x", start)

        assertTrue(directory.listFiles()!!.none { it.name.endsWith(".tmp") })
    }

    @Test
    fun fileNamesSortInTheSameOrderAsTheDates() {
        val names = (0 until 4).map { backupFileName(start + it * oneMinute) }

        assertEquals(names.sorted(), names)
    }
}
