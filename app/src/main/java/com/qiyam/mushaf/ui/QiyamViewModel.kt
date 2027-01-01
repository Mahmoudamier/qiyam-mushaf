package com.qiyam.mushaf.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.qiyam.mushaf.data.AppSettings
import com.qiyam.mushaf.data.BookmarkEntity
import com.qiyam.mushaf.data.BookmarkRepository
import com.qiyam.mushaf.data.HizbCompletion
import com.qiyam.mushaf.data.LastRead
import com.qiyam.mushaf.data.NavMode
import com.qiyam.mushaf.data.QiyamDatabase
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.data.QuranRepository
import com.qiyam.mushaf.data.SessionInfo
import com.qiyam.mushaf.data.SettingsStore
import com.qiyam.mushaf.util.HizbSession
import com.qiyam.mushaf.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface LastReadState {
    data object Loading : LastReadState
    data object None : LastReadState
    data class Present(val data: LastRead) : LastReadState
}

data class SessionStats(val pages: Int = 0, val hizbs: Int = 0, val juzs: Int = 0) {
    companion object {
        fun from(quran: QuranData?, session: SessionInfo, todayEpochDay: Long): SessionStats {
            if (quran == null || session.epochDay != todayEpochDay) return SessionStats()
            val pages = session.pages.filter { it in 1..quran.pages.size }
            if (pages.isEmpty()) return SessionStats()
            val hizbs = mutableSetOf<Int>()
            val juzs = mutableSetOf<Int>()
            for (n in pages) {
                val p = quran.page(n)
                hizbs += p.hizb..p.hizbEnd
                juzs += p.juz..p.juzEnd
            }
            return SessionStats(pages = pages.size, hizbs = hizbs.size, juzs = juzs.size)
        }
    }
}

class QiyamViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application.applicationContext
    private val quranRepository = QuranRepository(app)
    private val store = SettingsStore(app)
    private val database = QiyamDatabase.build(app)
    private val bookmarkRepository = BookmarkRepository(database.bookmarkDao())

    private val _quran = MutableStateFlow<QuranData?>(null)
    val quran: StateFlow<QuranData?> = _quran

    val settings: StateFlow<AppSettings> = store.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val lastReadState: StateFlow<LastReadState> = store.lastRead
        .map<LastRead?, LastReadState> { if (it == null) LastReadState.None else LastReadState.Present(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LastReadState.Loading)

    val bookmarks: StateFlow<List<BookmarkEntity>> = bookmarkRepository.bookmarks
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val session: StateFlow<SessionInfo> = store.session
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionInfo())

    /** The last hizb finished in a bounded session, or null when none was finished yet. */
    val lastHizbDone: StateFlow<HizbCompletion?> = store.lastHizbDone
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Incremented whenever the app is opened from a widget's "continue reading" action. */
    val continueEvent = MutableStateFlow(0)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _quran.value = quranRepository.load()
        }
    }

    fun requestContinue() {
        continueEvent.value += 1
    }

    fun consumeContinue() {
        continueEvent.value = 0
    }

    /**
     * Called when a mushaf page settles in the reader. The last-read position is always saved
     * automatically — no setting, no button. Bookmarks live in a different database and are
     * never touched here.
     */
    fun onPageViewed(page: Int) {
        val quran = _quran.value ?: return
        if (page !in 1..quran.pages.size) return
        viewModelScope.launch(Dispatchers.IO) {
            val today = LocalDate.now().toEpochDay()
            store.recordSessionPage(page, today)
            store.saveLastRead(quran.page(page))
            WidgetUpdater.refreshAsync(app)
        }
    }

    fun resetSession() {
        viewModelScope.launch(Dispatchers.IO) {
            store.resetSession(LocalDate.now().toEpochDay())
        }
    }

    /**
     * Called once when a bounded session reaches its last page having opened every page before
     * it. A finished hizb is remembered as "آخر حزب أتممته"; a finished juz counts both of its
     * hizbs, with the second one as the most recent.
     */
    fun onSessionFinished(kind: Int, number: Int) {
        val hizbs = HizbSession.hizbsFinished(kind, number)
        if (hizbs.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            store.markHizbsCompleted(hizbs)
        }
    }

    fun setNavMode(value: NavMode) = viewModelScope.launch(Dispatchers.IO) { store.setNavMode(value) }
    fun setReadingMode(value: com.qiyam.mushaf.data.ReadingMode) =
        viewModelScope.launch(Dispatchers.IO) { store.setReadingMode(value) }

    fun setAlarmEnabled(value: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            store.setAlarmEnabled(value)
            val s = store.settings.first()
            if (value) com.qiyam.mushaf.alarm.QiyamAlarmScheduler.schedule(app, s.alarmHour, s.alarmMinute)
            else com.qiyam.mushaf.alarm.QiyamAlarmScheduler.cancel(app)
        }
    }

    fun setAlarmTime(hour: Int, minute: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            store.setAlarmTime(hour, minute)
            if (store.settings.first().alarmEnabled) {
                com.qiyam.mushaf.alarm.QiyamAlarmScheduler.schedule(app, hour, minute)
            }
        }
    }

    fun addBookmark(name: String, page: Int) {
        val quran = _quran.value ?: return
        if (name.isBlank() || page !in 1..quran.pages.size) return
        viewModelScope.launch(Dispatchers.IO) {
            bookmarkRepository.add(name, quran.page(page))
        }
    }

    fun renameBookmark(id: Long, name: String) = viewModelScope.launch(Dispatchers.IO) {
        bookmarkRepository.rename(id, name)
    }

    fun deleteBookmark(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        bookmarkRepository.delete(id)
    }

    override fun onCleared() {
        super.onCleared()
        database.close()
    }
}
