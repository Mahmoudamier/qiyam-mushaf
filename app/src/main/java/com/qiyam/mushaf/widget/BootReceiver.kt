package com.qiyam.mushaf.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.qiyam.mushaf.alarm.QiyamAlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Re-publishes widgets after reboot or app update; their data lives in DataStore. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val interesting = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED,
        )
        if (action !in interesting) return
        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WidgetUpdater.updateAll(appContext)
                if (QiyamAlarmScheduler.isEnabled(appContext)) {
                    val (hour, minute) = QiyamAlarmScheduler.storedTime(appContext)
                    QiyamAlarmScheduler.schedule(appContext, hour, minute)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
