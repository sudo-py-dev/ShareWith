package com.share.with

import com.share.with.server.WebTemplates
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalizationTest {
    private val resDir: File = listOf(File("src/main/res"), File("app/src/main/res")).first { it.exists() }

    private fun keys(file: File): Set<String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length)
            .map { nodes.item(it) }
            .filter { it.attributes.getNamedItem("translatable")?.nodeValue != "false" }
            .map { it.attributes.getNamedItem("name").nodeValue }
            .toSet()
    }

    @Test
    fun everyLocaleHasTheSameKeysAsDefault() {
        val base = keys(File(resDir, "values/strings.xml"))
        val folders = listOf("values-ar", "values-es", "values-fr", "values-iw", "values-ru")
        for (folder in folders) {
            val other = keys(File(resDir, "$folder/strings.xml"))
            assertEquals(emptySet(), base - other, "$folder is missing keys")
            assertEquals(emptySet(), other - base, "$folder has extra keys")
        }
    }

    @Test
    fun noEmptyTranslations() {
        for (dir in resDir.listFiles { f -> f.name.startsWith("values") }!!) {
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(dir, "strings.xml"))
            val nodes = doc.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                assertTrue(nodes.item(i).textContent.isNotBlank(), "${dir.name}: ${nodes.item(i).attributes.getNamedItem("name").nodeValue} is empty")
            }
        }
    }

    @Test
    fun pickLanguageFollowsAcceptLanguage() {
        assertEquals("he", WebTemplates.pickLanguage("he-IL,he;q=0.9,en;q=0.8", "en"))
        assertEquals("he", WebTemplates.pickLanguage("iw", "en"))
        assertEquals("fr", WebTemplates.pickLanguage("de;q=0.9,fr-CA;q=0.8", "en"))
        assertEquals("ru", WebTemplates.pickLanguage("en;q=0.2,ru;q=0.9", "en"))
        assertEquals("es", WebTemplates.pickLanguage("de,ja", "es"))
        assertEquals("ar", WebTemplates.pickLanguage(null, "ar"))
        assertEquals("en", WebTemplates.pickLanguage("*", "en"))
    }

    @Test
    fun rtlOnlyForHebrewAndArabic() {
        assertTrue(WebTemplates.isRtl("he") && WebTemplates.isRtl("ar"))
        assertTrue(!WebTemplates.isRtl("en") && !WebTemplates.isRtl("ru"))
    }

    @Test
    fun pickerStringsAreTranslatedInEveryLocale() {
        val names = listOf("picker_select_folder", "picker_select_file", "picker_go_up", "cancel_button")
        fun values(folder: String): Map<String, String> {
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(resDir, "$folder/strings.xml"))
            val nodes = doc.getElementsByTagName("string")
            return (0 until nodes.length).associate { nodes.item(it).attributes.getNamedItem("name").nodeValue to nodes.item(it).textContent }
        }
        val base = values("values")
        for (folder in listOf("values-ar", "values-es", "values-fr", "values-iw", "values-ru")) {
            val other = values(folder)
            for (name in names) {
                assertTrue(other[name] != base[name], "$folder: $name is not translated")
            }
        }
    }

    @Test
    fun isolateLtrKeepsDotFilesAndPathsInOrder() {
        val wrapped = com.share.with.ui.components.isolateLtr(".AmazeData")
        assertEquals('\u2066', wrapped.first())
        assertEquals('\u2069', wrapped.last())
        assertEquals(".AmazeData", wrapped.substring(1, wrapped.length - 1))
    }
}
