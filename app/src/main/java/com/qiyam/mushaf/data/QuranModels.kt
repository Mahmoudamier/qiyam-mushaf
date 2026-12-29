package com.qiyam.mushaf.data

/** Metadata shown in the "about the mushaf" screen. */
data class QuranMeta(
    val title: String,
    val riwaya: String,
    val mushaf: String,
    val pages: Int,
    val ayahs: Int,
    val surahs: Int,
    val juz: Int,
    val hizb: Int,
    val rub: Int,
    val basmalah: String,
)

data class Surah(
    val n: Int,
    val name: String,
    val ayahs: Int,
    val startPage: Int,
    val revelation: String,
    val bismillah: Boolean,
)

/** A start position for a juz, hizb, or rub. */
data class DivisionStart(
    val n: Int,
    val page: Int,
    val surah: Int,
    val ayah: Int,
    val surahName: String,
    val juz: Int = 0,
    val hizb: Int = 0,
)

data class Word(
    val code: String,
    val verseKey: String,
    val isEnd: Boolean,
)

enum class LineKind { AYAH, HEADER, BASMALAH }

data class PageLine(
    val line: Int,
    val kind: LineKind,
    val surah: Int = 0,
    val centered: Boolean = false,
    val words: List<Word> = emptyList(),
)

data class MushafPage(
    val n: Int,
    val juz: Int,
    val juzEnd: Int,
    val hizb: Int,
    val hizbEnd: Int,
    val rub: Int,
    val rubEnd: Int,
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val surahEnd: Int,
    val ayahEnd: Int,
    val topHeader: Int,
    val verses: List<String>,
    val lines: List<PageLine>,
)

data class QuranData(
    val meta: QuranMeta,
    val surahs: List<Surah>,
    val juz: List<DivisionStart>,
    val hizb: List<DivisionStart>,
    val rub: List<DivisionStart>,
    val pages: List<MushafPage>,
) {
    fun page(number: Int): MushafPage {
        require(number in 1..pages.size) { "Page $number is outside 1..${pages.size}" }
        return pages[number - 1]
    }

    fun surah(number: Int): Surah = surahs.first { it.n == number }

    /** Short label such as "البقرة ١:٦" for a page's first ayah. */
    fun pageReference(number: Int): String {
        val p = page(number)
        return "${p.surahName} ${p.surah}:${p.ayah}"
    }
}
