package com.example.shelfandroid.data.backup

import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The name of a backup made at [nowMillis]. Names sort in the same order as the dates. */
fun backupFileName(nowMillis: Long): String =
    "shelf-backup-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date(nowMillis)) + ".json"

/** Writes backups into [directory] and keeps only the newest [keep] of them. */
class BackupFiles(
    private val directory: File,
    private val keep: Int = 3,
) {
    fun write(text: String, nowMillis: Long): File {
        directory.mkdirs()
        val target = File(directory, backupFileName(nowMillis))
        // Write to a temporary file first, then rename: a crash in the middle never leaves a
        // half-written backup that looks like a good one.
        val temporary = File(directory, target.name + ".tmp")
        temporary.writeText(text)
        if (!temporary.renameTo(target)) throw IOException("Could not create ${target.name}")
        list().dropLast(keep).forEach { it.delete() }
        return target
    }

    /** The backups on disk, oldest first. */
    fun list(): List<File> =
        directory.listFiles { file -> file.name.startsWith("shelf-backup-") && file.name.endsWith(".json") }
            ?.sortedBy { it.name }
            ?: emptyList()
}
