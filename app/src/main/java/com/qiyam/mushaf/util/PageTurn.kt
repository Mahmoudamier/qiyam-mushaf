package com.qiyam.mushaf.util

import android.view.KeyEvent

/**
 * Deliberate page-turn intents for praying with the mushaf. Taps never turn a page: an
 * accidental touch while standing must not flip the page, so turning requires a real swipe
 * (handled in the reader) or a volume-key press, eyes staying on the mushaf.
 *
 * Turning follows the physical Arabic book: the page is flipped rightwards, so a rightward
 * swipe brings the next page, and volume down means forward.
 */
object PageTurn {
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
