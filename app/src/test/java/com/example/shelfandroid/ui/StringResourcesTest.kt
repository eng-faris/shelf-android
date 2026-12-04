package com.example.shelfandroid.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * A translation can silently fall out of date: someone adds an English string and forgets the
 * Arabic one, and Arabic users see English. This test reads both files and compares them.
 * Gradle runs unit tests with the module folder (app/) as the working directory.
 */
class StringResourcesTest {

    private data class Entry(val name: String, val text: String, val translatable: Boolean)

    private fun read(path: String): List<Entry> {
        val file = File(path)
        assertTrue("missing file: ${file.absolutePath}", file.exists())
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).map { i ->
            val node = nodes.item(i)
            Entry(
                name = node.attributes.getNamedItem("name").nodeValue,
                text = node.textContent,
                translatable = node.attributes.getNamedItem("translatable")?.nodeValue != "false",
            )
        }
    }

    private val english = read("src/main/res/values/strings.xml")
    private val arabic = read("src/main/res/values-ar/strings.xml")

    @Test
    fun everyTranslatableEnglishStringHasAnArabicVersion() {
        val needed = english.filter { it.translatable }.map { it.name }.toSet()
        val have = arabic.map { it.name }.toSet()

        assertEquals("missing in Arabic: ${needed - have}", emptySet<String>(), needed - have)
    }

    @Test
    fun theArabicFileHasNoStringTheEnglishFileLacks() {
        val extra = arabic.map { it.name }.toSet() - english.map { it.name }.toSet()

        assertEquals("only in Arabic: $extra", emptySet<String>(), extra)
    }

    @Test
    fun placeholdersMatchInBothLanguages() {
        val placeholder = Regex("%\\d+\\$[sd]")
        english.forEach { en ->
            val ar = arabic.firstOrNull { it.name == en.name } ?: return@forEach
            assertEquals(
                "placeholders of ${en.name} differ",
                placeholder.findAll(en.text).map { it.value }.sorted().toList(),
                placeholder.findAll(ar.text).map { it.value }.sorted().toList(),
            )
        }
    }
}
