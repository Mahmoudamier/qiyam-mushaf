package com.qiyam.mushaf.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

internal val Context.qiyamDataStore: DataStore<Preferences> by preferencesDataStore(name = "qiyam_prefs")

enum class NavMode(val key: String, val label: String) {
    BOTH("both", "السحب والأزرار"),
    SWIPE("swipe", "السحب فقط"),
    BUTTONS("buttons", "الأزرار فقط");

    companion object {
        fun fromKey(key: String?): NavMode = entries.firstOrNull { it.key == key } ?: BOTH
    }
}

/** How the pages flow in the reader: flipping sideways (default) or one continuous vertical scroll. */
enum class ReadingMode(val key: String, val label: String) {
    HORIZONTAL("horizontal", "تقليب يمينًا وشمالًا"),
    VERTICAL("vertical", "تمرير عمودي متواصل");

    companion object {
        fun fromKey(key: String?): ReadingMode = entries.firstOrNull { it.key == key } ?: HORIZONTAL
    }
}

data class AppSettings(
    val autoSave: Boolean = true,
    val navMode: NavMode = NavMode.BOTH,
    val readingMode: ReadingMode = ReadingMode.HORIZONTAL,
    val alarmEnabled: Boolean = false,
    val alarmHour: Int = 3,
    val alarmMinute: Int = 0,
)

data class LastRead(
    val page: Int,
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val juz: Int,
    val hizb: Int,
    val rub: Int,
    val updatedAt: Long,
)

/** Reading session for one day: unique mushaf pages opened today. */
data class SessionInfo(
    val epochDay: Long = 0L,
    val pages: Set<Int> = emptySet(),
)

object PrefsKeys {
    val autoSave = booleanPreferencesKey("auto_save")
    val navMode = stringPreferencesKey("nav_mode")
    val readingMode = stringPreferencesKey("reading_mode")
    val alarmEnabled = booleanPreferencesKey("alarm_enabled")
    val alarmHour = intPreferencesKey("alarm_hour")
    val alarmMinute = intPreferencesKey("alarm_minute")

    val lastPage = intPreferencesKey("last_page")
    val lastSurah = intPreferencesKey("last_surah")
    val lastSurahName = stringPreferencesKey("last_surah_name")
    val lastAyah = intPreferencesKey("last_ayah")
    val lastJuz = intPreferencesKey("last_juz")
    val lastHizb = intPreferencesKey("last_hizb")
    val lastRub = intPreferencesKey("last_rub")
    val lastUpdatedAt = longPreferencesKey("last_updated_at")

    val sessionDate = longPreferencesKey("session_date")
    val sessionPages = stringPreferencesKey("session_pages")
}

class SettingsStore(context: Context) {
    private val appContext = context.applicationContext
    private val data = appContext.qiyamDataStore.data

    val settings: Flow<AppSettings> = data.map { p ->
        AppSettings(
            autoSave = p[PrefsKeys.autoSave] ?: true,
            navMode = NavMode.fromKey(p[PrefsKeys.navMode]),
            readingMode = ReadingMode.fromKey(p[PrefsKeys.readingMode]),
            alarmEnabled = p[PrefsKeys.alarmEnabled] ?: false,
            alarmHour = (p[PrefsKeys.alarmHour] ?: 3).coerceIn(0, 23),
            alarmMinute = (p[PrefsKeys.alarmMinute] ?: 0).coerceIn(0, 59),
        )
    }

    val lastRead: Flow<LastRead?> = data.map { p ->
        val page = p[PrefsKeys.lastPage] ?: return@map null
        if (page !in 1..604) return@map null
        LastRead(
            page = page,
            surah = p[PrefsKeys.lastSurah] ?: 1,
            surahName = p[PrefsKeys.lastSurahName] ?: "",
            ayah = p[PrefsKeys.lastAyah] ?: 1,
            juz = p[PrefsKeys.lastJuz] ?: 1,
            hizb = p[PrefsKeys.lastHizb] ?: 1,
            rub = p[PrefsKeys.lastRub] ?: 1,
            updatedAt = p[PrefsKeys.lastUpdatedAt] ?: 0L,
        )
    }

    val session: Flow<SessionInfo> = data.map { p ->
        SessionInfo(
            epochDay = p[PrefsKeys.sessionDate] ?: 0L,
            pages = parsePages(p[PrefsKeys.sessionPages]),
        )
    }

    suspend fun saveLastRead(page: MushafPage, now: Long = System.currentTimeMillis()) {
        appContext.qiyamDataStore.edit { p ->
            p[PrefsKeys.lastPage] = page.n
            p[PrefsKeys.lastSurah] = page.surah
            p[PrefsKeys.lastSurahName] = page.surahName
            p[PrefsKeys.lastAyah] = page.ayah
            p[PrefsKeys.lastJuz] = page.juz
            p[PrefsKeys.lastHizb] = page.hizb
            p[PrefsKeys.lastRub] = page.rub
            p[PrefsKeys.lastUpdatedAt] = now
        }
    }

    suspend fun recordSessionPage(page: Int, todayEpochDay: Long) {
        appContext.qiyamDataStore.edit { p ->
            val oldDay = p[PrefsKeys.sessionDate] ?: 0L
            val old = if (oldDay == todayEpochDay) parsePages(p[PrefsKeys.sessionPages]) else emptySet()
            val next = old + page
            p[PrefsKeys.sessionDate] = todayEpochDay
            p[PrefsKeys.sessionPages] = next.sorted().joinToString(",")
        }
    }

    suspend fun resetSession(todayEpochDay: Long) {
        appContext.qiyamDataStore.edit { p ->
            p[PrefsKeys.sessionDate] = todayEpochDay
            p[PrefsKeys.sessionPages] = ""
        }
    }

    suspend fun setAutoSave(value: Boolean) = appContext.qiyamDataStore.edit { it[PrefsKeys.autoSave] = value }
    suspend fun setNavMode(value: NavMode) = appContext.qiyamDataStore.edit { it[PrefsKeys.navMode] = value.key }
    suspend fun setReadingMode(value: ReadingMode) = appContext.qiyamDataStore.edit { it[PrefsKeys.readingMode] = value.key }
    suspend fun setAlarmEnabled(value: Boolean) = appContext.qiyamDataStore.edit { it[PrefsKeys.alarmEnabled] = value }
    suspend fun setAlarmTime(hour: Int, minute: Int) = appContext.qiyamDataStore.edit {
        it[PrefsKeys.alarmHour] = hour.coerceIn(0, 23)
        it[PrefsKeys.alarmMinute] = minute.coerceIn(0, 59)
    }

    companion object {
        fun parsePages(raw: String?): Set<Int> =
            raw?.split(',')?.mapNotNull { it.trim().toIntOrNull() }?.filter { it in 1..604 }?.toSet() ?: emptySet()
    }
}
