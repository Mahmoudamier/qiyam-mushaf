package com.qiyam.mushaf

import com.qiyam.mushaf.data.LineKind
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.data.QuranParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/** Verifies the bundled mushaf data (pages, verses, surahs, juz, hizb, rub). */
class QuranDataTest {

    companion object {
        private lateinit var data: QuranData

        @JvmStatic
        @BeforeClass
        fun load() {
            val file = File("src/main/assets/quran.json")
            assertTrue("quran.json asset must exist at ${file.absolutePath}", file.exists())
            data = QuranParser.parse(file.readText(Charsets.UTF_8))
        }
    }

    @Test
    fun metaAndCountsAreComplete() {
        assertEquals(604, data.meta.pages)
        assertEquals(6236, data.meta.ayahs)
        assertEquals(114, data.meta.surahs)
        assertEquals(30, data.meta.juz)
        assertEquals(60, data.meta.hizb)
        assertEquals(240, data.meta.rub)
        assertEquals("حفص عن عاصم", data.meta.riwaya)
        assertEquals(604, data.pages.size)
        assertEquals(114, data.surahs.size)
        assertEquals(30, data.juz.size)
        assertEquals(60, data.hizb.size)
        assertEquals(240, data.rub.size)
    }

    @Test
    fun surahsAreSequentialAndStartPagesAreMonotonic() {
        var previousPage = 0
        data.surahs.forEachIndexed { index, surah ->
            assertEquals(index + 1, surah.n)
            assertTrue("surah ${surah.n} name", surah.name.isNotBlank())
            assertTrue("surah ${surah.n} ayahs", surah.ayahs > 0)
            assertTrue("surah ${surah.n} page", surah.startPage in 1..604)
            assertTrue("surah ${surah.n} order", surah.startPage >= previousPage)
            previousPage = surah.startPage
            val first = data.page(surah.startPage)
            assertTrue(
                "surah ${surah.n} must start on its start page",
                first.verses.any { it.startsWith("${surah.n}:") },
            )
        }
        assertEquals(1, data.surah(1).startPage)
        assertEquals(2, data.surah(2).startPage)
        assertEquals(604, data.surah(114).startPage)
    }

    @Test
    fun ayahCountsMatchTheVersesOnPages() {
        val counted = mutableMapOf<Int, Int>()
        data.pages.forEach { page ->
            page.verses.forEach { key ->
                val surah = key.substringBefore(':').toInt()
                counted[surah] = (counted[surah] ?: 0) + 1
            }
        }
        data.surahs.forEach { surah ->
            assertEquals("ayah count of surah ${surah.n}", surah.ayahs, counted[surah.n] ?: 0)
        }
    }

    @Test
    fun everyVerseAppearsExactlyOnceAndInOrder() {
        val all = data.pages.flatMap { it.verses }
        assertEquals(6236, all.size)
        assertEquals(6236, all.distinct().size)
        val expected = buildList {
            data.surahs.forEach { surah ->
                for (ayah in 1..surah.ayahs) add("${surah.n}:$ayah")
            }
        }
        assertEquals(expected, all)
    }

    @Test
    fun pagesFollowTheFifteenLineGrid() {
        data.pages.forEachIndexed { index, page ->
            assertEquals(index + 1, page.n)
            assertTrue("page ${page.n} has verses", page.verses.isNotEmpty())
            assertTrue("page ${page.n} lines", page.lines.isNotEmpty())
            val numbers = page.lines.map { it.line }
            assertEquals("page ${page.n} duplicate lines", numbers.distinct(), numbers)
            assertTrue("page ${page.n} line range", numbers.all { it in 1..15 })
            assertTrue("page ${page.n} starts at line 1", numbers.first() == 1)
            assertEquals("page ${page.n} consecutive lines", (1..numbers.size).toList(), numbers)

            page.lines.forEach { line ->
                when (line.kind) {
                    LineKind.AYAH -> {
                        assertTrue("page ${page.n} line ${line.line} empty", line.words.isNotEmpty())
                        line.words.forEach { word ->
                            assertTrue("page ${page.n} blank word", word.code.isNotBlank())
                            assertTrue("page ${page.n} bad verse key", Regex("^\\d+:\\d+$").matches(word.verseKey))
                            assertTrue(
                                "page ${page.n} word from another page",
                                page.verses.contains(word.verseKey),
                            )
                        }
                    }

                    LineKind.HEADER -> {
                        assertTrue("page ${page.n} header surah", line.surah in 1..114)
                        assertTrue("page ${page.n} header words", line.words.isEmpty())
                    }

                    LineKind.BASMALAH -> {
                        assertTrue("page ${page.n} basmalah words", line.words.isEmpty())
                    }
                }
            }
        }
    }

    @Test
    fun basmalahFlagsMatchTheMadinahMushaf() {
        assertFalse(data.surah(1).bismillah) // Al-Fatihah: the Basmalah is ayah 1
        assertFalse(data.surah(9).bismillah) // At-Tawbah has no Basmalah
        assertEquals(112, data.surahs.count { it.bismillah })
        assertEquals(112, data.pages.sumOf { p -> p.lines.count { it.kind == LineKind.BASMALAH } })
        assertEquals(114, data.pages.sumOf { p -> p.lines.count { it.kind == LineKind.HEADER } } + data.pages.count { it.topHeader != 0 })
    }

    @Test
    fun divisionsCoverThirtySixtyAndTwoHundredForty() {
        assertEquals((1..30).toList(), data.juz.map { it.n })
        assertEquals((1..60).toList(), data.hizb.map { it.n })
        assertEquals((1..240).toList(), data.rub.map { it.n })

        var lastPage = 0
        data.juz.forEach { juz ->
            assertTrue("juz ${juz.n} page", juz.page in 1..604)
            assertTrue("juz ${juz.n} order", juz.page >= lastPage)
            lastPage = juz.page
            val page = data.page(juz.page)
            assertTrue("juz ${juz.n} start verse on its page", page.verses.contains("${juz.surah}:${juz.ayah}"))
            assertEquals(juz.surah, data.surah(juz.surah).n)
            assertEquals(data.surah(juz.surah).name, juz.surahName)
        }

        lastPage = 0
        data.hizb.forEach { hizb ->
            assertTrue("hizb ${hizb.n} order", hizb.page >= lastPage)
            lastPage = hizb.page
            val page = data.page(hizb.page)
            assertTrue("hizb ${hizb.n} start verse on its page", page.verses.contains("${hizb.surah}:${hizb.ayah}"))
            assertEquals("hizb ${hizb.n} juz", (hizb.n - 1) / 2 + 1, hizb.juz)
        }

        lastPage = 0
        data.rub.forEach { rub ->
            assertTrue("rub ${rub.n} order", rub.page >= lastPage)
            lastPage = rub.page
            val page = data.page(rub.page)
            assertTrue("rub ${rub.n} start verse on its page", page.verses.contains("${rub.surah}:${rub.ayah}"))
            assertEquals("rub ${rub.n} hizb", (rub.n - 1) / 4 + 1, rub.hizb)
            assertEquals("rub ${rub.n} juz", (rub.n - 1) / 8 + 1, rub.juz)
        }
    }

    @Test
    fun firstAndLastPositionsAreKnown() {
        assertEquals(1, data.page(1).juz)
        assertEquals(30, data.page(604).juz)
        assertEquals(30, data.page(604).juzEnd)
        assertEquals(60, data.page(604).hizbEnd)
        assertTrue(data.page(2).lines.any { it.kind == LineKind.BASMALAH })
        assertTrue(data.page(2).lines.any { it.kind == LineKind.HEADER && it.surah == 2 })
        assertNotNull(data.pages.firstOrNull { it.topHeader != 0 })
    }

    @Test
    fun pageOutOfRangeIsRejected() {
        try {
            data.page(0)
            fail("page 0 must not exist")
        } catch (expected: IllegalArgumentException) {
            // expected
        }
        try {
            data.page(605)
            fail("page 605 must not exist")
        } catch (expected: IllegalArgumentException) {
            // expected
        }
    }
}
