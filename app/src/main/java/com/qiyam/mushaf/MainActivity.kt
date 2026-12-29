package com.qiyam.mushaf

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.qiyam.mushaf.ui.QiyamRoot
import com.qiyam.mushaf.ui.theme.QiyamTheme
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
