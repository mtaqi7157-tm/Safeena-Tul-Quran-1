package com.example

import com.example.data.local.ArabicNormalizer
import com.example.data.local.DuaCategories
import com.example.data.local.InitialSeedData
import com.example.ui.navigation.SafeenatRoutes
import com.example.util.HijriDateHelper
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class QuranDataAndNavigationUnitTest {

    private fun locateQuranAsset(): File {
        val candidates = listOf(
            File("src/main/assets/quran_data.json"),
            File("app/src/main/assets/quran_data.json")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate quran_data.json from ${File(".").absolutePath}")
    }

    @Suppress("UNCHECKED_CAST")
    private class SimpleJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) error("Unexpected EOF")
            return when (val ch = src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> { pos += 4; null }
                else -> if (ch == '-' || ch.isDigit()) parseNumber() else error("Unexpected char '$ch' at $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (src[pos] == '}') { pos++; return map }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                if (src[pos] != ':') error("Expected ':' at $pos")
                pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (src[pos]) {
                    ',' -> pos++
                    '}' -> { pos++; return map }
                    else -> error("Expected ',' or '}' at $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (src[pos] == ']') { pos++; return list }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when (src[pos]) {
                    ',' -> pos++
                    ']' -> { pos++; return list }
                    else -> error("Expected ',' or ']' at $pos")
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        val esc = src[pos++]
                        when (esc) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> sb.append(esc)
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            error("Unterminated string")
        }

        private fun parseBoolean(): Boolean {
            return if (src.startsWith("true", pos)) { pos += 4; true } else { pos += 5; false }
        }

        private fun parseNumber(): Int {
            val start = pos
            if (src[pos] == '-') pos++
            while (pos < src.length && src[pos].isDigit()) pos++
            return src.substring(start, pos).toInt()
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
    }

    @Suppress("UNCHECKED_CAST")
    @Test
    fun `quran_data json contains all 114 surahs, 30 juz, and 6236 ayahs with Jalandhry Urdu mapping`() {
        val raw = locateQuranAsset().readText(Charsets.UTF_8)
        val root = SimpleJsonParser(raw).parseValue() as Map<String, Any?>
        val surahs = root["surahs"] as List<Map<String, Any?>>
        val ayahs = root["ayahs"] as List<Map<String, Any?>>

        assertEquals(114, surahs.size)
        assertEquals(6236, ayahs.size)

        val surahIds = mutableSetOf<Int>()
        val expectedCounts = mutableMapOf<Int, Int>()
        for ((i, s) in surahs.withIndex()) {
            val id = s["id"] as Int
            assertEquals(i + 1, id)
            assertTrue(surahIds.add(id))
            assertTrue((s["nameAr"] as String).isNotBlank())
            assertTrue((s["nameUr"] as String).isNotBlank())
            assertTrue((s["englishName"] as String).isNotBlank())
            assertTrue((s["revelationType"] as String) in listOf("Meccan", "Medinan"))
            expectedCounts[id] = s["ayahCount"] as Int
        }

        assertEquals(7, expectedCounts[1])
        assertEquals(286, expectedCounts[2])
        assertEquals(6, expectedCounts[114])
        assertEquals(6236, expectedCounts.values.sum())

        val actualCounts = mutableMapOf<Int, Int>()
        val juzSet = mutableSetOf<Int>()
        for ((i, a) in ayahs.withIndex()) {
            assertEquals(i + 1, a["globalNumber"] as Int)
            val sId = a["surahId"] as Int
            val numInSurah = a["numberInSurah"] as Int
            val juz = a["juz"] as Int
            juzSet.add(juz)

            val prevCount = actualCounts.getOrDefault(sId, 0)
            assertEquals("Out-of-order ayah in surah $sId", prevCount + 1, numInSurah)
            actualCounts[sId] = prevCount + 1

            assertTrue("Blank Arabic at $sId:$numInSurah", (a["textAr"] as String).isNotBlank())
            assertTrue("Blank Urdu Jalandhry at $sId:$numInSurah", (a["textUr"] as String).isNotBlank())
            assertTrue("Blank English at $sId:$numInSurah", (a["textEn"] as String).isNotBlank())
        }

        assertEquals(30, juzSet.size)
        assertEquals((1..30).toSet(), juzSet)
        assertEquals(expectedCounts, actualCounts)
    }

    @Test
    fun `centralized navigation generates exact routes for all 114 surahs and clamps invalid IDs`() {
        for (surahId in 1..114) {
            assertEquals("reader/$surahId?ayah=1", SafeenatRoutes.reader(surahId, 1))
        }
        assertEquals("reader/2?ayah=255", SafeenatRoutes.reader(2, 255))
        assertEquals("reader/1?ayah=1", SafeenatRoutes.reader(-5, 0))
        assertEquals("reader/114?ayah=6", SafeenatRoutes.reader(200, 6))
    }

    @Test
    fun `arabic normalizer strips diacritics for accurate Quran search`() {
        val uthmani = "قُلْ هُوَ ٱللَّهُ أَحَدٌ"
        val normalized = ArabicNormalizer.normalize(uthmani)
        val queryNormalized = ArabicNormalizer.normalize("قل هو الله")
        assertTrue(normalized.contains(queryNormalized))

        val rahman = ArabicNormalizer.normalize("ٱلرَّحْمَٰنِ")
        assertTrue(rahman.contains("الرحمن"))
    }

    @Test
    fun `authentic seed data covers all 8 dua categories, reciters, hadiths, and calendar events`() {
        val duas = InitialSeedData.defaultDuas()
        val categoriesPresent = duas.map { it.category }.toSet()
        for (cat in DuaCategories.allCategories) {
            assertTrue("Missing Dua category: $cat", cat in categoriesPresent)
        }
        assertTrue(duas.all { it.arabicText.isNotBlank() && it.urduTranslation.isNotBlank() && it.reference.isNotBlank() })

        val reciters = InitialSeedData.defaultReciters()
        assertTrue(reciters.isNotEmpty())
        assertTrue(reciters.all { it.ayahBaseUrl.startsWith("https://") && it.surahBaseUrl.startsWith("https://") })

        val hadiths = InitialSeedData.defaultHadiths()
        assertTrue(hadiths.all { it.reference.isNotBlank() && it.arabicText.isNotBlank() && it.urduTranslation.isNotBlank() })

        val events = InitialSeedData.defaultCalendarEvents()
        assertTrue(events.size >= 8)
        assertEquals(12, HijriDateHelper.allMonthNames().size)
    }
}
