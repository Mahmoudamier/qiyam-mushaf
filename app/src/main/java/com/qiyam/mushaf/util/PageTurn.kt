package com.qiyam.mushaf.util

import android.view.KeyEvent

/**
 * Page-turn intents for praying with the mushaf: the worshipper cannot swipe much while standing,
 * so turning a page must be possible with the smallest possible movement — a tap on a page edge or
 * a press of a volume key, eyes staying on the mushaf.
 *
 * Turning a page follows the physical Arabic book: the page is flipped rightwards, so a rightward
 * swipe (or a tap on the right edge) brings the next page, and volume down means forward.
 */
object PageTurn {
    /** Taps within this fraction of either screen edge turn the page; the centre toggles the controls. */
    const val EDGE_FRACTION = 0.30f

    /** Page delta for a tap at [xFraction] of the page width (0 = left edge): +1 next (right edge), -1 previous, 0 centre. */
    fun forEdgeTap(xFraction: Float): Int = when {
        xFraction < EDGE_FRACTION -> -1
        xFraction > 1f - EDGE_FRACTION -> 1
        else -> 0
    }

    /** Page delta for a hardware key event: volume down turns forward, volume up goes back. */
    fun forVolumeKey(keyCode: Int): Int = when (keyCode) {
        KeyEvent.KEYCODE_VOLUME_DOWN -> 1
        KeyEvent.KEYCODE_VOLUME_UP -> -1
        else -> 0
    }
}

/**
 * Bridge between the activity's key handling and the reader screen, which registers itself only
 * while it is showing the mushaf. The handler returns true when it turned a page
 * (the key event is then consumed and the volume stays unchanged).
 */
object ReaderVolumeKeys {
    @Volatile
    var handler: ((delta: Int) -> Boolean)? = null
}
