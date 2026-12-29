package com.qiyam.mushaf.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Pure-JVM parser so the bundled mushaf data can be verified by unit tests. */
object QuranParser {
    fun parse(json: String): QuranData {
        val root = JSONObject(json)
        val metaObj = root.getJSONObject("meta")
        val meta = QuranMeta(
            title = metaObj.getString("title"),
            riwaya = metaObj.getString("riwaya"),
            mushaf = metaObj.getString("mushaf"),
            pages = metaObj.getInt("pages"),
            ayahs = metaObj.getInt("ayahs"),
            surahs = metaObj.getInt("surahs"),
            juz = metaObj.getInt("juz"),
            hizb = metaObj.getInt("hizb"),
            rub = metaObj.getInt("rub"),
            basmalah = metaObj.getString("basmalah"),
        )

        val surahs = root.getJSONArray("surahs").objects().map {
            Surah(
                n = it.getInt("n"),
                name = it.getString("name"),
                ayahs = it.getInt("ayahs"),
                startPage = it.getInt("startPage"),
                revelation = it.getString("revelation"),
                bismillah = it.getBoolean("bismillah"),
            )
        }
        val juz = root.getJSONArray("juz").objects().map { it.toDivision() }
        val hizb = root.getJSONArray("hizb").objects().map { it.toDivision() }
        val rub = root.getJSONArray("rub").objects().map { it.toDivision() }
        val pages = root.getJSONArray("pages").objects().map { obj ->
            val lines = obj.getJSONArray("lines").objects().map { line ->
                val kind = when (line.getString("k")) {
                    "h" -> LineKind.HEADER
                    "b" -> LineKind.BASMALAH
                    else -> LineKind.AYAH
                }
                val words = if (line.has("w")) {
                    val arr = line.getJSONArray("w")
                    (0 until arr.length()).map { i ->
                        val w = arr.getJSONArray(i)
                        Word(code = w.getString(0), verseKey = w.getString(1), isEnd = w.getInt(2) == 1)
                    }
                } else emptyList()
                PageLine(
                    line = line.getInt("l"),
                    kind = kind,
                    surah = line.optInt("s", 0),
                    centered = line.optBoolean("c", false),
                    words = words,
                )
            }
            MushafPage(
                n = obj.getInt("n"),
                juz = obj.getInt("juz"),
                juzEnd = obj.getInt("juzEnd"),
                hizb = obj.getInt("hizb"),
                hizbEnd = obj.getInt("hizbEnd"),
                rub = obj.getInt("rub"),
                rubEnd = obj.getInt("rubEnd"),
                surah = obj.getInt("surah"),
                surahName = obj.getString("surahName"),
                ayah = obj.getInt("ayah"),
                surahEnd = obj.getInt("surahEnd"),
                ayahEnd = obj.getInt("ayahEnd"),
                topHeader = obj.optInt("topHeader", 0),
                verses = obj.getJSONArray("verses").let { arr -> (0 until arr.length()).map { arr.getString(it) } },
                lines = lines,
            )
        }
        return QuranData(meta, surahs, juz, hizb, rub, pages)
    }

    private fun JSONObject.toDivision() = DivisionStart(
        n = getInt("n"),
        page = getInt("page"),
        surah = getInt("surah"),
        ayah = getInt("ayah"),
        surahName = getString("surahName"),
        juz = optInt("juz", 0),
        hizb = optInt("hizb", 0),
    )

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
}

class QuranRepository(private val context: Context) {
    @Volatile
    private var cached: QuranData? = null

    fun load(): QuranData {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: QuranParser.parse(
                context.assets.open("quran.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            ).also { cached = it }
        }
    }
}
