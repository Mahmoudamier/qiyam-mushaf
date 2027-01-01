package com.qiyam.mushaf

import com.qiyam.mushaf.alarm.QiyamAlarmScheduler
import com.qiyam.mushaf.data.NavMode
import com.qiyam.mushaf.data.QuranParser
import com.qiyam.mushaf.data.ReadingMode
import com.qiyam.mushaf.data.SessionInfo
import com.qiyam.mushaf.data.SettingsStore
import com.qiyam.mushaf.ui.SessionStats
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.HizbSession
import com.qiyam.mushaf.util.PageTurn
import com.qiyam.mushaf.util.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDateTime

class LogicTest {
    private val quran by lazy {
        QuranParser.parse(File("src/main/assets/quran.json").readText(Charsets.UTF_8))
    }

    @Test
    fun arabicDigitsConvertBothWays() {
        assertEquals("١٢٣٤٥٦٧٨٩٠", ArabicText.digits("1234567890"))
        assertEquals("٦٠٤", ArabicText.digits(604))
        assertEquals("293", ArabicText.toWesternDigits("٢٩٣"))
        assertEquals("293", ArabicText.toWesternDigits("۲۹۳"))
        assertEquals("12", ArabicText.toWesternDigits("12"))
        assertEquals("١٠٠٪", ArabicText.percent(1.0f))
        assertEquals("٨٥٪", ArabicText.percent(0.85f))
        assertEquals("٣", ArabicText.range(3, 3))
        assertEquals("٢–٥", ArabicText.range(2, 5))
    }

    @Test
    fun storedSessionPagesAreSanitised() {
        assertEquals(setOf(1, 2, 3, 604), SettingsStore.parsePages("1,2,3, 999, abc, 604, 0, -4"))
        assertEquals(emptySet<Int>(), SettingsStore.parsePages(null))
        assertEquals(emptySet<Int>(), SettingsStore.parsePages(""))
        assertEquals(setOf(5), SettingsStore.parsePages("5,5,5"))
    }

    @Test
    fun navigationModeFallsBackSafely() {
        assertEquals(NavMode.BOTH, NavMode.fromKey(null))
        assertEquals(NavMode.BOTH, NavMode.fromKey("unknown"))
        assertEquals(NavMode.SWIPE, NavMode.fromKey("swipe"))
        assertEquals(NavMode.BUTTONS, NavMode.fromKey("buttons"))
        assertEquals(3, NavMode.entries.size)
    }

    @Test
    fun sessionStatsCountPagesHizbsAndJuz() {
        val today = 20_000L
        val stats = SessionStats.from(quran, SessionInfo(epochDay = today, pages = setOf(1, 2, 3)), today)
        assertEquals(3, stats.pages)
        assertEquals(1, stats.hizbs)
        assertEquals(1, stats.juzs)
    }

    @Test
    fun sessionStatsSpanningJuzAreCountedDistinctly() {
        val today = 20_000L
        // Page 21 is the last page of juz 1 / hizb 2; page 22 starts juz 2 / hizb 3;
        // page 30 is still juz 2 / hizb 3; page 582 opens juz 30 / hizb 59.
        val stats = SessionStats.from(quran, SessionInfo(epochDay = today, pages = setOf(21, 22, 30, 582)), today)
        assertEquals(4, stats.pages)
        assertEquals(3, stats.hizbs)
        assertEquals(3, stats.juzs)
    }

    @Test
    fun sessionStatsIgnoreOtherDaysAndInvalidPages() {
        val today = 20_000L
        assertEquals(SessionStats(), SessionStats.from(quran, SessionInfo(epochDay = today - 1, pages = setOf(1, 2)), today))
        assertEquals(SessionStats(), SessionStats.from(quran, SessionInfo(epochDay = today, pages = setOf(0, 605)), today))
        assertEquals(SessionStats(), SessionStats.from(null, SessionInfo(epochDay = today, pages = setOf(1)), today))
    }

    @Test
    fun hizbRangesCoverTheMushafExactly() {
        // Start pages of the 60 hizbs in the printed Madinah mushaf, in order.
        val expectedStarts = listOf(
            1, 11, 22, 32, 42, 51, 62, 72, 82, 92, 102, 112, 121, 132, 142, 151,
            162, 173, 182, 192, 201, 212, 222, 231, 242, 252, 262, 272, 282, 292,
            302, 312, 322, 332, 342, 352, 362, 371, 382, 392, 402, 413, 422, 431, 442,
            451, 462, 472, 482, 491, 502, 513, 522, 531, 542, 553, 562, 572, 582, 591,
        )
        assertEquals(60, quran.hizb.size)
        assertEquals(expectedStarts, quran.hizb.map { it.page })
        // Each hizb runs from its start page up to (but excluding) the next hizb's start;
        // the last one runs to page 604. Counts are 9, 10, 11 ... and sum to 604.
        var covered = 0
        quran.hizb.forEachIndexed { index, h ->
            val nextStart = if (index < quran.hizb.lastIndex) quran.hizb[index + 1].page else 605
            val count = nextStart - h.page
            assertTrue("hizb ${h.n} count $count", count in 9..14)
            covered += count
        }
        assertEquals(604, covered)
        assertEquals(10, 11 - quran.hizb[0].page)
        assertEquals(14, 605 - quran.hizb[59].page)
    }

    @Test
    fun juzAndRubRangesCoverTheMushafExactly() {
        fun covered(pages: List<Int>): Int {
            var total = 0
            for (i in pages.indices) {
                val next = if (i < pages.lastIndex) pages[i + 1] else 605
                val count = next - pages[i]
                assertTrue("range at $i count $count", count in 1..48)
                total += count
            }
            return total
        }
        assertEquals(30, quran.juz.size)
        assertEquals(604, covered(quran.juz.map { it.page }))
        assertEquals(240, quran.rub.size)
        assertEquals(604, covered(quran.rub.map { it.page }))
        // Juz 1 starts at the Fatiha (page 1); the last rub ends at the final page.
        assertEquals(1, quran.juz.first().page)
        assertTrue(604 - quran.rub.last().page + 1 in 1..10)
    }

    @Test
    fun alarmNextOccurrenceRollsToTomorrow() {
        val before = LocalDateTime.of(2026, 12, 30, 2, 0)
        assertEquals(LocalDateTime.of(2026, 12, 30, 3, 30), QiyamAlarmScheduler.nextOccurrence(3, 30, before))
        val after = LocalDateTime.of(2026, 12, 30, 4, 0)
        assertEquals(LocalDateTime.of(2026, 12, 31, 3, 30), QiyamAlarmScheduler.nextOccurrence(3, 30, after))
        val exactly = LocalDateTime.of(2026, 12, 30, 3, 30)
        assertEquals(LocalDateTime.of(2026, 12, 31, 3, 30), QiyamAlarmScheduler.nextOccurrence(3, 30, exactly))
        val midnight = LocalDateTime.of(2026, 12, 30, 23, 59)
        assertEquals(LocalDateTime.of(2026, 12, 31, 0, 0), QiyamAlarmScheduler.nextOccurrence(0, 0, midnight))
    }

    @Test
    fun githubVersionsCompareSemantically() {
        assertTrue(UpdateChecker.isNewer("v1.2.0", "1.1.0"))
        assertTrue(UpdateChecker.isNewer("1.10.0", "1.9.9"))
        assertTrue(UpdateChecker.isNewer("2.0.0", "1.99.99"))
        assertFalse(UpdateChecker.isNewer("v1.1.0", "1.1.0"))
        assertFalse(UpdateChecker.isNewer("1.0.9", "1.1.0"))
        assertFalse(UpdateChecker.isNewer("1.2", "1.2.0"))
        assertEquals(ReadingMode.HORIZONTAL, ReadingMode.fromKey("unknown"))
        assertEquals(ReadingMode.VERTICAL, ReadingMode.fromKey("vertical"))
    }

    @Test
    fun githubReleaseApkAssetIsPicked() {
        val json = org.json.JSONObject(
            """{"assets":[
                {"name":"checksums.txt","browser_download_url":"https://example.com/sums","size":10},
                {"name":"qiyam-1.3.2-release.apk","browser_download_url":"https://example.com/qiyam.apk","size":149000000}
            ]}""",
        )
        assertEquals("https://example.com/qiyam.apk" to 149000000L, UpdateChecker.parseApkAsset(json))
        assertEquals("" to 0L, UpdateChecker.parseApkAsset(org.json.JSONObject("{}")))
        assertEquals("" to 0L, UpdateChecker.parseApkAsset(org.json.JSONObject("""{"assets":[]}""")))
    }

    @Test
    fun prayerPageTurnsUseVolumeKeysOnly() {
        // Taps never turn a page (an accidental touch must not flip it); the volume keys do:
        // KEYCODE_VOLUME_DOWN = 25 turns forward, KEYCODE_VOLUME_UP = 24 goes back.
        assertEquals(1, PageTurn.forVolumeKey(25))
        assertEquals(-1, PageTurn.forVolumeKey(24))
        assertEquals(0, PageTurn.forVolumeKey(66))
    }

    @Test
    fun lastReadAndBookmarksUseSeparateStores() {
        // Last read lives in DataStore preferences, bookmarks in a dedicated Room database.
        val prefsSource = File("src/main/java/com/qiyam/mushaf/data/SettingsStore.kt").readText()
        val bookmarkSource = File("src/main/java/com/qiyam/mushaf/data/Bookmarks.kt").readText()
        val viewModelSource = File("src/main/java/com/qiyam/mushaf/ui/QiyamViewModel.kt").readText()
        assertTrue(prefsSource.contains("saveLastRead"))
        assertTrue(bookmarkSource.contains("@Entity(tableName = \"bookmarks\")"))
        assertFalse("bookmark code must not touch last-read keys", bookmarkSource.contains("PrefsKeys.lastPage"))
        assertTrue(viewModelSource.contains("store.saveLastRead(quran.page(page))"))
        assertFalse(
            "viewModel must not mutate bookmarks when a page is viewed",
            viewModelSource.substringAfter("fun onPageViewed").substringBefore("fun resetSession").contains("bookmarkRepository"),
        )
    }

    @Test
    fun storedCompletedHizbsAreSanitised() {
        assertEquals(setOf(1, 4, 60), SettingsStore.parseHizbs("1,4, 61, abc, 60, 0, -3"))
        assertEquals(emptySet<Int>(), SettingsStore.parseHizbs(null))
        assertEquals(emptySet<Int>(), SettingsStore.parseHizbs(""))
    }

    @Test
    fun hizbSessionOnlyCountsWhenEveryPageWasOpened() {
        // Reading hizb 1 in order (pages 1..10) finishes it…
        val start = quran.hizbStartPage(1)
        val end = quran.hizbEndPage(1)
        assertEquals(1, start)
        assertEquals(10, end)
        var visited = emptySet<Int>()
        for (page in start..end) visited = visited + page
        assertTrue(HizbSession.covers(visited, start, end))
        // …while jumping straight to the last page does not.
        assertFalse(HizbSession.covers(setOf(end), start, end))
        assertFalse(HizbSession.covers(visited - 5, start, end))
        // Revisiting pages never loses earlier ones; the encoding round-trips.
        assertEquals(setOf(1, 2, 10), HizbSession.decode(HizbSession.encode(setOf(10, 1, 2, 2))))
        assertEquals(emptySet<Int>(), HizbSession.decode("0, 605, x"))
        assertFalse(HizbSession.covers(visited, 5, 4))
    }

    @Test
    fun finishedSessionsMapToTheirHizbs() {
        // A hizb session finishes its own hizb; a juz session finishes its two hizbs in order.
        assertEquals(listOf(1), HizbSession.hizbsFinished(HizbSession.KIND_HIZB, 1))
        assertEquals(listOf(7), HizbSession.hizbsFinished(HizbSession.KIND_HIZB, 7))
        assertEquals(listOf(1, 2), HizbSession.hizbsFinished(HizbSession.KIND_JUZ, 1))
        assertEquals(listOf(59, 60), HizbSession.hizbsFinished(HizbSession.KIND_JUZ, 30))
        // A rub session or an open reading finishes no hizb; out-of-range numbers are ignored.
        assertEquals(emptyList<Int>(), HizbSession.hizbsFinished(HizbSession.KIND_RUB, 1))
        assertEquals(emptyList<Int>(), HizbSession.hizbsFinished(0, 1))
        assertEquals(emptyList<Int>(), HizbSession.hizbsFinished(HizbSession.KIND_HIZB, 61))
        assertEquals(emptyList<Int>(), HizbSession.hizbsFinished(HizbSession.KIND_JUZ, 31))
    }

    @Test
    fun everyHizbHasAValidPageRangeAndJuz() {
        assertEquals(11, quran.hizbStartPage(2))
        assertEquals(21, quran.hizbEndPage(2))
        assertEquals(591, quran.hizbStartPage(60))
        assertEquals(604, quran.hizbEndPage(60))
        for (n in 1..60) {
            val s = quran.hizbStartPage(n)
            val e = quran.hizbEndPage(n)
            assertTrue("hizb $n range $s..$e", s <= e && e - s + 1 in 9..14)
            assertEquals(quran.hizb.first { it.n == n }.juz, quran.hizbJuz(n))
            assertTrue(quran.hizbJuz(n) in 1..30)
        }
    }
}
