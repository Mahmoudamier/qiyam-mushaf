package com.qiyam.mushaf

import com.qiyam.mushaf.data.NavMode
import com.qiyam.mushaf.data.QuranParser
import com.qiyam.mushaf.data.SessionInfo
import com.qiyam.mushaf.data.SettingsStore
import com.qiyam.mushaf.ui.SessionStats
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.PageTurn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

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
    fun prayerPageTurnsUseEdgesAndVolumeKeys() {
        // RTL mushaf: the left edge is the next page, the right edge the previous one.
        assertEquals(1, PageTurn.forEdgeTap(0f))
        assertEquals(1, PageTurn.forEdgeTap(0.29f))
        assertEquals(0, PageTurn.forEdgeTap(0.30f))
        assertEquals(0, PageTurn.forEdgeTap(0.5f))
        assertEquals(0, PageTurn.forEdgeTap(0.70f))
        assertEquals(-1, PageTurn.forEdgeTap(0.71f))
        assertEquals(-1, PageTurn.forEdgeTap(1f))
        // KeyEvent.KEYCODE_VOLUME_DOWN = 25 turns forward; KEYCODE_VOLUME_UP = 24 goes back.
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
}
