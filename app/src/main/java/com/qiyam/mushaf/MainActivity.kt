package com.qiyam.mushaf

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.qiyam.mushaf.ui.QiyamRoot
import com.qiyam.mushaf.ui.theme.QiyamTheme
import com.qiyam.mushaf.util.PageTurn
import com.qiyam.mushaf.util.ReaderVolumeKeys
import com.qiyam.mushaf.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    /** Incremented every time the activity is opened from a widget's continue action. */
    private val continueRequests = MutableStateFlow(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        setContent {
            QiyamTheme {
                QiyamRoot(continueRequests)
            }
        }
    }

    /**
     * While the reader is open, the volume keys turn the mushaf page instead of changing the
     * volume: the phone usually rests on a stand during qiyam, and a thumb barely has to move to
     * reach them. Key repeats are ignored so holding a key never skips pages.
     */
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            val delta = PageTurn.forVolumeKey(event.keyCode)
            if (delta != 0 && ReaderVolumeKeys.handler?.invoke(delta) == true) return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action == WidgetUpdater.ACTION_OPEN_CONTINUE ||
            intent.getBooleanExtra(WidgetUpdater.EXTRA_OPEN_CONTINUE, false)
        ) {
            lifecycleScope.launch { continueRequests.value += 1 }
        }
    }
}
