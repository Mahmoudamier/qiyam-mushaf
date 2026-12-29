package com.qiyam.mushaf.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.datastore.preferences.core.Preferences
import com.qiyam.mushaf.MainActivity
import com.qiyam.mushaf.R
import com.qiyam.mushaf.data.PrefsKeys
import com.qiyam.mushaf.data.qiyamDataStore
import com.qiyam.mushaf.util.ArabicText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class WidgetData(
    val page: Int?,
    val surahName: String,
    val juz: Int,
    val hizb: Int,
)

object WidgetUpdater {
    const val ACTION_OPEN_CONTINUE = "com.qiyam.mushaf.action.OPEN_CONTINUE"
    const val EXTRA_OPEN_CONTINUE = "open_continue"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun read(prefs: Preferences): WidgetData {
        val page = prefs[PrefsKeys.lastPage]?.takeIf { it in 1..604 }
        return WidgetData(
            page = page,
            surahName = prefs[PrefsKeys.lastSurahName].orEmpty(),
            juz = prefs[PrefsKeys.lastJuz] ?: 1,
            hizb = prefs[PrefsKeys.lastHizb] ?: 1,
        )
    }

    fun refreshAsync(context: Context) {
        val appContext = context.applicationContext
        scope.launch { updateAll(appContext) }
    }

    suspend fun updateAll(context: Context) {
        val prefs = context.qiyamDataStore.data.first()
        val data = read(prefs)
        val manager = AppWidgetManager.getInstance(context) ?: return
        updateSmall(context, manager, data)
        updateMedium(context, manager, data)
    }

    private fun updateSmall(context: Context, manager: AppWidgetManager, data: WidgetData) {
        val ids = manager.getAppWidgetIds(ComponentName(context, SmallWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val views = RemoteViews(context.packageName, R.layout.widget_small)
        val has = data.page != null
        views.setTextViewText(R.id.widget_small_page, if (has) "صفحة ${ArabicText.digits(data.page!!)}" else "ابدأ القراءة")
        views.setTextViewText(R.id.widget_small_surah, if (has) data.surahName else "قيام الليل")
        views.setTextViewText(R.id.widget_small_continue, if (has) "متابعة القراءة ›" else "ابدأ الآن ›")
        val pending = continueIntent(context, 4101)
        views.setOnClickPendingIntent(R.id.widget_small_root, pending)
        views.setOnClickPendingIntent(R.id.widget_small_continue, pending)
        manager.updateAppWidget(ComponentName(context, SmallWidgetProvider::class.java), views)
    }

    private fun updateMedium(context: Context, manager: AppWidgetManager, data: WidgetData) {
        val ids = manager.getAppWidgetIds(ComponentName(context, MediumWidgetProvider::class.java))
        if (ids.isEmpty()) return
        val views = RemoteViews(context.packageName, R.layout.widget_medium)
        val has = data.page != null
        views.setTextViewText(R.id.widget_medium_surah, if (has) data.surahName else "لم تبدأ القراءة بعد")
        views.setTextViewText(R.id.widget_medium_page, if (has) "صفحة ${ArabicText.digits(data.page!!)}" else "—")
        views.setTextViewText(
            R.id.widget_medium_meta,
            if (has) "الجزء ${ArabicText.digits(data.juz)} • الحزب ${ArabicText.digits(data.hizb)}" else "اضغط لبدء القراءة"
        )
        views.setTextViewText(R.id.widget_medium_continue, if (has) "متابعة القراءة" else "ابدأ القراءة")
        val pending = continueIntent(context, 4102)
        views.setOnClickPendingIntent(R.id.widget_medium_root, pending)
        views.setOnClickPendingIntent(R.id.widget_medium_continue, pending)
        manager.updateAppWidget(ComponentName(context, MediumWidgetProvider::class.java), views)
    }

    private fun continueIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_CONTINUE
            putExtra(EXTRA_OPEN_CONTINUE, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class SmallWidgetProvider : android.appwidget.AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.refreshAsync(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.refreshAsync(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        WidgetUpdater.refreshAsync(context)
    }
}

class MediumWidgetProvider : android.appwidget.AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdater.refreshAsync(context)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdater.refreshAsync(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle,
    ) {
        WidgetUpdater.refreshAsync(context)
    }
}
