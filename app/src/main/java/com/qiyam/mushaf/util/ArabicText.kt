package com.qiyam.mushaf.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ArabicText {
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar"))

    fun digits(value: Int): String = digits(value.toString())

    fun digits(value: Long): String = digits(value.toString())

    fun digits(input: String): String = buildString(input.length) {
        for (ch in input) {
            append(if (ch in '0'..'9') arabicDigits[ch - '0'] else ch)
        }
    }

    /** Converts Arabic-Indic (٠-٩) and Persian (۰-۹) digits to ASCII digits for parsing. */
    fun toWesternDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                else -> append(ch)
            }
        }
    }

    fun range(start: Int, end: Int): String =
        if (start == end) digits(start) else "${digits(start)}–${digits(end)}"

    fun percent(fraction: Float): String = "${digits((fraction * 100).toInt())}٪"

    fun formatDate(millis: Long): String {
        if (millis <= 0L) return ""
        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        return digits(dateFormatter.format(date))
    }
}
