package com.qiyam.mushaf.util

/**
 * Completion rules for the bounded sessions (hizb / juz / rub).
 *
 * A session only counts as finished when every page between its first and last page was
 * actually opened during the session — jumping straight to the last page (from the page-jump
 * dialog) never marks a hizb as completed.
 */
object HizbSession {
    /** Session kind passed to the reader: 1 = hizb, 2 = juz, 3 = rub. */
    const val KIND_HIZB = 1
    const val KIND_JUZ = 2
    const val KIND_RUB = 3

    /** Serialises the visited pages compactly so they can be kept across configuration changes. */
    fun encode(visited: Set<Int>): String = visited.sorted().joinToString(",")

    fun decode(raw: String?): Set<Int> =
        raw?.split(',')?.mapNotNull { it.trim().toIntOrNull() }?.filter { it in 1..604 }?.toSet() ?: emptySet()

    /** True when every page of the session range has been opened. */
    fun covers(visited: Set<Int>, start: Int, end: Int): Boolean =
        start <= end && (start..end).all { it in visited }

    /**
     * The hizbs finished when a bounded session of [kind] and division number [number] ends,
     * in reading order. A juz holds two hizbs; a rub or an open reading finishes none.
     */
    fun hizbsFinished(kind: Int, number: Int): List<Int> = when (kind) {
        KIND_HIZB -> if (number in 1..60) listOf(number) else emptyList()
        KIND_JUZ -> if (number in 1..30) listOf(number * 2 - 1, number * 2) else emptyList()
        else -> emptyList()
    }
}
