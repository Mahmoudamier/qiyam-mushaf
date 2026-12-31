package com.qiyam.mushaf.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** A newer release published on GitHub, with its in-app downloadable APK asset. */
data class LatestRelease(
    val version: String,
    val name: String,
    /** Release page on GitHub (fallback information only). */
    val url: String,
    /** Direct APK asset download URL; blank when the release carries no APK. */
    val apkUrl: String = "",
    val apkSize: Long = 0L,
)

/**
 * Checks GitHub Releases for a newer build and downloads its APK inside the app — the only
 * moments the app uses the internet (and only when the device is online). Checking and
 * downloading fail gracefully offline and never block reading: the mushaf itself stays offline.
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

    /** Picks the APK asset (download URL + size) out of a release JSON payload. */
    fun parseApkAsset(json: JSONObject): Pair<String, Long> {
        val assets = json.optJSONArray("assets") ?: return "" to 0L
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            if (name.endsWith(".apk", ignoreCase = true)) {
                return asset.optString("browser_download_url") to asset.optLong("size", 0L)
            }
        }
        return "" to 0L
    }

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
                    val (apkUrl, apkSize) = parseApkAsset(json)
                    LatestRelease(
                        version = tag.removePrefix("v"),
                        name = json.optString("name").ifBlank { tag },
                        url = json.optString("html_url"),
                        apkUrl = apkUrl,
                        apkSize = apkSize,
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }

    /** Where downloaded update APKs live inside the app cache. */
    fun updateDir(context: Context): File =
        File(context.cacheDir, "updates").apply { mkdirs() }

    /**
     * Downloads the release APK into the app cache, reporting [onProgress] in 0..1 (or -1 when
     * the size is unknown). Returns the downloaded file; throws on network/HTTP failure.
     */
    suspend fun downloadApk(
        context: Context,
        release: LatestRelease,
        onProgress: (Float) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        require(release.apkUrl.isNotBlank()) { "no apk asset" }
        val dir = updateDir(context)
        val target = File(dir, "qiyam-${release.version}.apk")
        val connection = (URL(release.apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 30000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "QiyamMushaf")
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("http ${connection.responseCode}")
            }
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: release.apkSize
            var done = 0L
            connection.inputStream.use { input ->
                target.outputStream().use { out ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        done += read
                        onProgress(if (total > 0) done.toFloat() / total else -1f)
                    }
                }
            }
            if (total > 0 && target.length() != total) {
                target.delete()
                error("incomplete download")
            }
            target
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }
}
