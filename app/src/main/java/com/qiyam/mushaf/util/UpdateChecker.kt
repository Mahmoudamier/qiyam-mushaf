package com.qiyam.mushaf.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** A newer release published on GitHub. */
data class LatestRelease(val version: String, val name: String, val url: String)

/**
 * Checks GitHub Releases for a newer build, the one moment the app uses the internet (and only
 * when the device is online). Checking fails silently offline and never blocks reading:
 * the mushaf itself stays fully offline.
 */
object UpdateChecker {
    private const val API_URL = "https://api.github.com/repos/Mahmoudamier/qiyam-mushaf/releases/latest"
    private const val PREFS = "update_check"
    private const val KEY_LAST_CHECK = "last_check_ms"
    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** True when [candidate] (with or without a leading "v") is a higher version than [current]. */
    fun isNewer(candidate: String, current: String): Boolean {
        val a = parse(candidate)
        val b = parse(current)
        val n = maxOf(a.size, b.size)
        for (i in 0 until n) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun parse(v: String): List<Int> =
        v.trim().removePrefix("v").split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }

    /**
     * Returns the latest release when it is newer than [currentVersion], null when up to date,
     * offline, or (unless [force]) the last successful check was less than a day ago.
     */
    suspend fun check(context: Context, currentVersion: String, force: Boolean = false): LatestRelease? =
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!force && System.currentTimeMillis() - prefs.getLong(KEY_LAST_CHECK, 0L) < DAY_MS) {
                return@withContext null
            }
            try {
                val connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "QiyamMushaf")
                }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                prefs.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
                val tag = json.optString("tag_name")
                if (tag.isNotBlank() && isNewer(tag, currentVersion)) {
                    LatestRelease(
                        version = tag.removePrefix("v"),
                        name = json.optString("name").ifBlank { tag },
                        url = json.optString("html_url"),
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
}
