package com.qiyam.mushaf.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.qiyam.mushaf.MainActivity
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The qiyam (night prayer) alarm: a daily, gentle reminder at the time the user chooses.
 * Scheduling state is mirrored in SharedPreferences so the receiver and the boot receiver can
 * reschedule the next occurrence without touching DataStore.
 */
object QiyamAlarmScheduler {
    private const val PREFS = "qiyam_alarm"
    private const val REQUEST_CODE = 7001

    /** Next local date-time at [hour]:[minute] strictly after [now] (tomorrow if today's time has passed). */
    fun nextOccurrence(hour: Int, minute: Int, now: LocalDateTime = LocalDateTime.now()): LocalDateTime {
        val today = now.toLocalDate().atTime(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        return if (today.isAfter(now)) today else today.plusDays(1)
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("enabled", false)

    fun storedTime(context: Context): Pair<Int, Int> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return p.getInt("hour", 3) to p.getInt("minute", 0)
    }

    fun schedule(context: Context, hour: Int, minute: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", true)
            .putInt("hour", hour)
            .putInt("minute", minute)
            .apply()
        val trigger = nextOccurrence(hour, minute).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context)
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
        if (exactAllowed) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    fun cancel(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", false)
            .apply()
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, QiyamAlarmReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

/** Fires the qiyam notification and arms the alarm for the next night. */
class QiyamAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        QiyamNotifier.show(appContext)
        if (QiyamAlarmScheduler.isEnabled(appContext)) {
            val (hour, minute) = QiyamAlarmScheduler.storedTime(appContext)
            QiyamAlarmScheduler.schedule(appContext, hour, minute)
        }
    }
}

object QiyamNotifier {
    const val CHANNEL_ID = "qiyam_alarm"
    private const val NOTIFICATION_ID = 7002

    fun show(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        val channel = android.app.NotificationChannel(
            CHANNEL_ID,
            "منبّه قيام الليل",
            android.app.NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "تنبيه يومي بوقت قيام الليل"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 400, 200, 400, 200, 600)
        }
        manager.createNotificationChannel(channel)

        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("قيام الليل")
            .setContentText("حان وقت قيام الليل — تقبّل الله منك")
            .setStyle(NotificationCompat.BigTextStyle().bigText("حان وقت قيام الليل — تقبّل الله منك. افتح المصحف وابدأ ركعاتك على مهل."))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(0, 400, 200, 400, 200, 600))
            .build()
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS denied: the alarm fired silently; nothing more we can do here.
        }
    }
}
