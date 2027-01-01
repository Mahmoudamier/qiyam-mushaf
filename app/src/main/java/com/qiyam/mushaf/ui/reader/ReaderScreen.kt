package com.qiyam.mushaf.ui.reader

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiyam.mushaf.data.BookmarkEntity
import com.qiyam.mushaf.data.MushafPage
import com.qiyam.mushaf.data.NavMode
import com.qiyam.mushaf.data.ReadingMode
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.ui.QiyamViewModel
import com.qiyam.mushaf.ui.components.DeleteBookmarkDialog
import com.qiyam.mushaf.ui.components.PrimaryButton
import com.qiyam.mushaf.ui.components.RenameBookmarkDialog
import com.qiyam.mushaf.ui.components.RoundIconButton
import com.qiyam.mushaf.ui.components.ScreenLoading
import com.qiyam.mushaf.ui.theme.ErrorRed
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.ForestDeep
import com.qiyam.mushaf.ui.theme.Gold
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.GoldSoft
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.PagePaper
import com.qiyam.mushaf.ui.theme.PagePaperEdge
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.ReaderBackground
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageDeep
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.HizbSession
import com.qiyam.mushaf.util.ReaderVolumeKeys
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val AUTO_HIDE_MS = 5000L

/** A horizontal drag of 12 % of the page width is enough to turn the page. */
private const val FLIP_FRACTION = 0.12f

/** A flick faster than this (dp/s) turns the page however short it is. */
private const val FLIP_VELOCITY_DP = 420f

/** Duration of the settle animation after a drag. */
private const val SNAP_MS = 260

/**
 * Page turning for the mushaf: the page follows the finger one-to-one and, on release, settles on
 * the neighbouring page when the swipe covered at least 12 % of the width or was a quick flick.
 * The pager itself stays passive so nothing (touch slop, nested scrollables, half-screen
 * thresholds) can make turning a page feel heavy.
 */
private fun Modifier.pageTurnGesture(
    enabled: Boolean,
    pagerState: PagerState,
    scope: CoroutineScope,
    total: Int,
    firstIndex: Int = 0,
    lastIndex: Int = total - 1,
): Modifier = this.pointerInput(enabled, total, firstIndex, lastIndex) {
    if (!enabled) return@pointerInput
    val tracker = VelocityTracker()
    val flickVelocity = FLIP_VELOCITY_DP.dp.toPx()
    var startPage = 0
    var startX = 0f
    var totalDx = 0f
    var snapJob: Job? = null

    fun settle(target: Int, duration: Int) {
        snapJob?.cancel()
        snapJob = scope.launch {
            pagerState.animateScrollToPage(
                page = target.coerceIn(firstIndex, lastIndex),
                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
            )
        }
    }

    detectHorizontalDragGestures(
        onDragStart = { offset ->
            snapJob?.cancel()
            startPage = pagerState.currentPage
            startX = offset.x
            totalDx = 0f
            tracker.resetTracking()
            tracker.addPosition(SystemClock.uptimeMillis(), offset)
        },
        onHorizontalDrag = { change, dragAmount ->
            change.consume()
            // Measured from the touchdown point, so the distance the finger actually travelled
            // counts — dragAmount alone starts only after the touch slop has been consumed.
            totalDx = change.position.x - startX
            tracker.addPosition(change.uptimeMillis, change.position)
            // Like turning a physical Arabic book, the page is flipped rightwards to move
            // forward: a rightward drag sends a positive delta towards the next page, and the
            // page follows the finger in the same direction.
            pagerState.dispatchRawDelta(dragAmount)
        },
        onDragEnd = {
            val vx = tracker.calculateVelocity().x
            val threshold = size.width * FLIP_FRACTION
            val toNext = totalDx >= threshold || vx >= flickVelocity
            val toPrev = totalDx <= -threshold || vx <= -flickVelocity
            val target = when {
                toNext && !toPrev -> startPage + 1
                toPrev && !toNext -> startPage - 1
                else -> startPage
            }
            val pages = kotlin.math.abs(target - startPage)
            settle(target, if (pages == 0) 180 else SNAP_MS)
        },
        onDragCancel = { settle(startPage, 180) },
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    viewModel: QiyamViewModel,
    startPage: Int,
    onBack: () -> Unit,
    endPage: Int = 0,
    sessionKind: Int = 0,
) {
    val quran by viewModel.quran.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val data = quran
    if (data == null) {
        ScreenLoading()
        return
    }

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val activity = remember(view) { context.findActivity() }

    // The system bars are hidden while reading, which zeroes the window insets. Remember the
    // largest inset ever seen so the overlay bars never slide under the status/navigation bars
    // when they are revealed again.
    val liveTop = WindowInsets.statusBars.getTop(density)
    val liveBottom = WindowInsets.navigationBars.getBottom(density)
    var safeTopPx by remember { mutableIntStateOf(0) }
    var safeBottomPx by remember { mutableIntStateOf(0) }
    SideEffect {
        if (liveTop > safeTopPx) safeTopPx = liveTop
        if (liveBottom > safeBottomPx) safeBottomPx = liveBottom
    }
    val safeTop = with(density) { safeTopPx.toDp() }
    val safeBottom = with(density) { safeBottomPx.toDp() }
    val window = activity?.window
    val total = data.pages.size
    val initialPage = startPage.coerceIn(1, total)
    // A hizb/juz session stays inside its own pages: it starts at the division's first page and
    // ends at its last page instead of continuing into the next division. kind: 1 hizb, 2 juz.
    val bounded = endPage in initialPage..total
    val sessionStart = initialPage
    val sessionEnd = if (bounded) endPage else total
    val firstIndex = if (bounded) sessionStart - 1 else 0
    val lastIndex = sessionEnd - 1
    val sessionCount = sessionEnd - sessionStart + 1
    val pagerState = rememberPagerState(initialPage = initialPage - 1, pageCount = { total })
    // List items are relative to the session (0 = its first page), so the initial item is
    // always 0 — passing the absolute firstIndex here clamped a hizb session to its last page.
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 0)
    val scope = rememberCoroutineScope()

    // The mushaf opens clean: no white control bars flash over the page. One tap anywhere
    // brings the controls, the next tap hides them again.
    var controlsVisible by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var showBookmarkSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showCompletion by remember { mutableStateOf(false) }
    val sheetOpen = showBookmarkSheet || showJumpDialog

    val verticalMode = settings.readingMode == ReadingMode.VERTICAL
    val currentIndex = if (verticalMode) {
        (firstIndex + listState.firstVisibleItemIndex).coerceIn(firstIndex, lastIndex)
    } else {
        pagerState.currentPage.coerceIn(0, total - 1)
    }
    val currentPage = data.page(currentIndex + 1)
    val pageBookmarks = remember(bookmarks, currentPage.n) { bookmarks.filter { it.page == currentPage.n } }
    // The page is always shown at 100%: its size suits the eye and needs no control.
    val swipeEnabled = settings.navMode != NavMode.BUTTONS && !verticalMode
    // The volume keys turn the page with the least possible movement while praying. Taps never
    // turn a page: an accidental touch must not flip it. Volume keys stay available in the
    // vertical scroll too, and follow the swipe availability (off in buttons-only mode).
    val volumeEnabled = verticalMode || settings.navMode != NavMode.BUTTONS
    val sheetOpenNow by rememberUpdatedState(sheetOpen)
    val volumeNow by rememberUpdatedState(volumeEnabled)

    fun wake() {
        tick++
        if (!controlsVisible) controlsVisible = true
    }

    // ---- Completion of a bounded session (hizb / juz) ----
    // Only the pages actually opened during this session count, so jumping straight to the last
    // page never records a hizb as finished. Kept as text so it survives rotation.
    val sessionNumber = remember(sessionStart, sessionKind, data) {
        when (sessionKind) {
            HizbSession.KIND_HIZB -> data.hizb.firstOrNull { it.page == sessionStart }?.n ?: data.page(sessionStart).hizb
            HizbSession.KIND_JUZ -> data.juz.firstOrNull { it.page == sessionStart }?.n ?: data.page(sessionStart).juz
            HizbSession.KIND_RUB -> data.rub.firstOrNull { it.page == sessionStart }?.n ?: data.page(sessionStart).rub
            else -> 0
        }
    }
    var visitedRaw by rememberSaveable(sessionStart, sessionEnd) { mutableStateOf("") }
    var completionRecorded by rememberSaveable(sessionStart, sessionEnd) { mutableStateOf(false) }

    fun noteSessionPage(pageNo: Int) {
        if (!bounded || completionRecorded) return
        val before = HizbSession.decode(visitedRaw)
        val visited = if (pageNo in before) before else (before + pageNo).also { visitedRaw = HizbSession.encode(it) }
        // Checked on every visit to the last page, not only the first one: after jumping ahead
        // and reading the skipped pages back, returning to the last page still finishes the session.
        if (pageNo == sessionEnd && HizbSession.covers(visited, sessionStart, sessionEnd)) {
            completionRecorded = true
            viewModel.onSessionFinished(sessionKind, sessionNumber)
        }
    }

    // ---- Persist last read + record today's session when a page settles ----
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.distinctUntilChanged().collect { index ->
            if (!verticalMode) {
                viewModel.onPageViewed(index + 1)
                noteSessionPage(index + 1)
            }
        }
    }
    LaunchedEffect(listState, verticalMode) {
        if (!verticalMode) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }.distinctUntilChanged().collect { item ->
            viewModel.onPageViewed(firstIndex + item + 1)
            noteSessionPage(firstIndex + item + 1)
        }
    }
    // ---- Warm the fonts of neighbouring pages so turning a page is instant ----
    LaunchedEffect(pagerState, data) {
        snapshotFlow { pagerState.settledPage }.distinctUntilChanged().collect { index ->
            withContext(Dispatchers.IO) {
                for (p in intArrayOf(index - 1, index, index + 1)) {
                    if (p in 0 until total) PageFonts.page(context, p + 1)
                }
            }
        }
    }
    LaunchedEffect(listState, verticalMode, data) {
        if (!verticalMode) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }.distinctUntilChanged().collect { item ->
            val index = firstIndex + item
            withContext(Dispatchers.IO) {
                for (p in intArrayOf(index - 1, index, index + 1)) {
                    if (p in firstIndex..lastIndex) PageFonts.page(context, p + 1)
                }
            }
        }
    }

    // ---- Auto-hide controls after a quiet period (night reading mode) ----
    LaunchedEffect(controlsVisible, tick, sheetOpen) {
        if (controlsVisible && !sheetOpen) {
            delay(AUTO_HIDE_MS)
            controlsVisible = false
        }
    }

    // ---- The "hizb completed" note fades away on its own ----
    LaunchedEffect(showCompletion) {
        if (showCompletion) {
            delay(3500)
            showCompletion = false
        }
    }

    // ---- Immersive while reading: the phone's own bars (clock, signal, battery on top and
    // the gesture bar below) hide with the controls and return only on a tap, so nothing but
    // the mushaf is in view while praying. A swipe from an edge briefly shows them (system
    // transient behavior), and a tap toggles the controls — and the bars with them. ----
    DisposableEffect(window, view, controlsVisible) {
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            if (controlsVisible) {
                controller.show(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose { }
    }

    // ---- The screen simply stays on while the mushaf is open ----
    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // Brightness is the phone's own: the app never overrides it (only the reset on exit below
    // clears any override a previous version may have left).

    // ---- Dark system icons on the light paper page; restore window settings on exit ----
    DisposableEffect(window, view) {
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = true
        controller?.isAppearanceLightNavigationBars = true
        onDispose {
            if (window != null) {
                controller?.show(WindowInsetsCompat.Type.systemBars())
                controller?.isAppearanceLightStatusBars = true
                controller?.isAppearanceLightNavigationBars = true
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val attrs = window.attributes
                attrs.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = attrs
            }
        }
    }

    fun goTo(index: Int) {
        val target = index.coerceIn(firstIndex, lastIndex)
        wake()
        scope.launch {
            if (verticalMode) listState.animateScrollToItem(target - firstIndex)
            else pagerState.animateScrollToPage(target)
        }
    }

    /**
     * Turns one page silently — for edge taps and volume keys while praying. It never shows the
     * controls (they stay hidden if they were hidden, and only their hide timer restarts), and it
     * answers with a soft haptic tick so the turn is felt without looking away from the mushaf.
     */
    fun turnPageSilently(delta: Int): Boolean {
        val from = if (verticalMode) {
            (firstIndex + listState.firstVisibleItemIndex).coerceIn(firstIndex, lastIndex)
        } else {
            pagerState.currentPage
        }
        if (!verticalMode && pagerState.isScrollInProgress) return false
        val target = from + delta
        if (target !in firstIndex..lastIndex) {
            if (bounded && delta > 0 && from == lastIndex) showCompletion = true
            return false
        }
        if (controlsVisible) tick++
        scope.launch {
            if (verticalMode) {
                listState.animateScrollToItem(target - firstIndex)
            } else {
                pagerState.animateScrollToPage(
                    page = target,
                    animationSpec = tween(durationMillis = SNAP_MS, easing = FastOutSlowInEasing),
                )
            }
        }
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        return true
    }

    // ---- Volume keys turn the page while reading (handled in MainActivity.dispatchKeyEvent) ----
    DisposableEffect(Unit) {
        ReaderVolumeKeys.handler = { delta ->
            if (!sheetOpenNow && volumeNow) turnPageSilently(delta) else false
        }
        onDispose { ReaderVolumeKeys.handler = null }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PagePaperEdge)
            .pointerInput(Unit) {
                // A tap anywhere on the page only toggles the controls — it never turns the page,
                // so an accidental touch while standing cannot flip it. detectTapGestures ignores
                // anything that became a swipe, so turning a page never pops the controls up.
                detectTapGestures(onTap = {
                    if (sheetOpenNow) return@detectTapGestures
                    if (controlsVisible) {
                        controlsVisible = false
                    } else {
                        controlsVisible = true
                        tick++
                    }
                })
            }
            .pageTurnGesture(
                enabled = swipeEnabled,
                pagerState = pagerState,
                scope = scope,
                total = total,
                firstIndex = firstIndex,
                lastIndex = lastIndex,
            ),
    ) {
        // The mushaf page itself is the whole screen: paper edge to edge, behind the system bars.
        // Horizontal (default): the pager is driven by pageTurnGesture, which turns the page on a
        // short, light swipe. Vertical: the pages form one continuous scroll, top to bottom.
        if (verticalMode) {
            val viewportHeight = LocalConfiguration.current.screenHeightDp.dp
            val sessionPages = remember(sessionStart, sessionEnd) { (sessionStart..sessionEnd).toList() }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(sessionPages, key = { it }) { pageNumber ->
                    Box(modifier = Modifier.fillMaxWidth().height(viewportHeight)) {
                        PagePane(page = data.page(pageNumber), quran = data)
                    }
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = false,
                beyondViewportPageCount = 1,
                key = { it },
            ) { index ->
                PagePane(
                    page = data.page(index + 1),
                    quran = data,
                )
            }
        }

        // ---------------- Hizb completed note (bounded sessions only) ----------------
        AnimatedVisibility(
            visible = showCompletion,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = safeBottom + 92.dp),
        ) {
            Box(
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(50), ambientColor = Forest.copy(alpha = 0.18f), spotColor = Forest.copy(alpha = 0.22f))
                    .clip(RoundedCornerShape(50))
                    .background(Forest)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = if (sessionKind == 2) {
                        "أتممتَ الجزء ${ArabicText.digits(sessionNumber)} — تقبّل الله منك"
                    } else if (sessionKind == 3) {
                        "أتممتَ الربع ${ArabicText.digits(sessionNumber)} — تقبّل الله منك"
                    } else {
                        "أتممتَ الحزب ${ArabicText.digits(sessionNumber)} — تقبّل الله منك"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = Paper,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }

        // ---------------- Top controls: three floating buttons that leave the page uncovered ----------------
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 3 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = safeTop + 6.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FloatingCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                    onClick = onBack,
                )
                Spacer(Modifier.weight(1f))
                FloatingCircleButton(
                    icon = if (pageBookmarks.isNotEmpty()) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "العلامات المرجعية",
                    tint = if (pageBookmarks.isNotEmpty()) GoldDeep else Forest,
                    onClick = {
                        wake()
                        showBookmarkSheet = true
                    },
                )
            }
        }

        // ---------------- Bottom pill: position, progress and page-turn buttons ----------------
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 3 },
            exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 3 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Row(
                modifier = Modifier
                    .padding(bottom = safeBottom + 10.dp)
                    .padding(horizontal = 16.dp)
                    .shadow(
                        14.dp,
                        RoundedCornerShape(30.dp),
                        ambientColor = Forest.copy(alpha = 0.16f),
                        spotColor = Forest.copy(alpha = 0.20f),
                    )
                    .clip(RoundedCornerShape(30.dp))
                    .background(Paper)
                    .border(1.dp, Line.copy(alpha = 0.85f), RoundedCornerShape(30.dp))
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (settings.navMode != NavMode.SWIPE) {
                    BigNavButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "الصفحة السابقة",
                        enabled = currentIndex > firstIndex,
                        onClick = { goTo(currentIndex - 1) },
                    )
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            wake()
                            showJumpDialog = true
                        }
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${currentPage.surahName} • ${ArabicText.digits(currentIndex + 1)} / ${ArabicText.digits(total)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Forest,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (bounded && sessionKind == 2) {
                            "الجزء ${ArabicText.digits(sessionNumber)} • صفحة ${ArabicText.digits(currentPage.n - sessionStart + 1)} من ${ArabicText.digits(sessionCount)} في هذا الجزء"
                        } else if (bounded && sessionKind == 3) {
                            "الربع ${ArabicText.digits(sessionNumber)} • صفحة ${ArabicText.digits(currentPage.n - sessionStart + 1)} من ${ArabicText.digits(sessionCount)} في هذا الربع"
                        } else if (bounded) {
                            "الحزب ${ArabicText.digits(sessionNumber)} • صفحة ${ArabicText.digits(currentPage.n - sessionStart + 1)} من ${ArabicText.digits(sessionCount)} في هذا الحزب"
                        } else {
                            "الجزء ${ArabicText.digits(currentPage.juz)} • الحزب ${ArabicText.digits(currentPage.hizb)} • الربع ${ArabicText.digits(currentPage.rub)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(132.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SageDeep),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    if (bounded) {
                                        (currentPage.n - sessionStart + 1f) / sessionCount
                                    } else {
                                        (currentIndex + 1f) / total
                                    },
                                )
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Gold),
                        )
                    }
                }
                if (settings.navMode != NavMode.SWIPE) {
                    BigNavButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "الصفحة التالية",
                        enabled = currentIndex < lastIndex,
                        onClick = { goTo(currentIndex + 1) },
                    )
                }
            }
        }
    }

    if (showBookmarkSheet) {
        BookmarkSheet(
            page = currentPage,
            pageBookmarks = pageBookmarks,
            onAdd = { name -> viewModel.addBookmark(name, currentPage.n) },
            onRename = { id, name -> viewModel.renameBookmark(id, name) },
            onDelete = { id -> viewModel.deleteBookmark(id) },
            onOpen = { page -> goTo(page - 1) },
            onDismiss = {
                showBookmarkSheet = false
                tick++
            },
        )
    }

    if (showJumpDialog) {
        PageJumpDialog(
            total = total,
            onDismiss = {
                showJumpDialog = false
                tick++
            },
            onGo = { page ->
                showJumpDialog = false
                goTo(page - 1)
            },
        )
    }
}

@Composable
private fun PagePane(page: MushafPage, quran: QuranData) {
    // The page is always exactly the viewport at 100%: no scrollable is attached, so nothing
    // competes with the pager for a horizontal drag — every swipe turns the page immediately.
    MushafPageSheet(page = page, quran = quran, modifier = Modifier.fillMaxSize())
}

@Composable
private fun FloatingCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Forest,
    size: Dp = 48.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                10.dp,
                CircleShape,
                ambientColor = Forest.copy(alpha = 0.20f),
                spotColor = Forest.copy(alpha = 0.24f),
            )
            .clip(CircleShape)
            .background(Paper)
            .border(1.dp, Line.copy(alpha = 0.9f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun BigNavButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (enabled) Sage else SageLight)
            .border(1.dp, if (enabled) SageDeep else Line, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) Forest else Muted.copy(alpha = 0.45f),
            modifier = Modifier.size(22.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BookmarkSheet(
    page: MushafPage,
    pageBookmarks: List<BookmarkEntity>,
    onAdd: (String) -> Unit,
    onRename: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    onOpen: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var renaming by remember { mutableStateOf<BookmarkEntity?>(null) }
    var deleting by remember { mutableStateOf<BookmarkEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paper,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Line) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("علامات هذه الصفحة", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "صفحة ${ArabicText.digits(page.n)} • ${page.surahName} • الآية ${ArabicText.digits(page.ayah)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
                RoundIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "إغلاق",
                    onClick = onDismiss,
                    container = SageLight,
                    tint = InkSoft,
                )
            }
            Spacer(Modifier.height(14.dp))

            if (pageBookmarks.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pageBookmarks.forEach { bookmark ->
                        BookmarkRow(
                            bookmark = bookmark,
                            onOpen = {
                                onOpen(bookmark.page)
                                onDismiss()
                            },
                            onRename = { renaming = bookmark },
                            onDelete = { deleting = bookmark },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Line.copy(alpha = 0.75f))
                Spacer(Modifier.height(16.dp))
            }

            Text(
                text = if (pageBookmarks.isEmpty()) "احفظ هذا الموضع" else "إضافة علامة أخرى",
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "سمّ العلامة باسم يسهل عليك العودة إليها. العلامات مستقلة عن آخر موضع قراءة.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("مثال: بداية القيام", color = Muted.copy(alpha = 0.6f)) },
                shape = RoundedCornerShape(16.dp),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Forest,
                    unfocusedBorderColor = Line,
                    cursorColor = Forest,
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink,
                    focusedContainerColor = SageLight,
                    unfocusedContainerColor = SageLight,
                ),
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("بداية القيام", "موضع الاستكمال", "مراجعة").forEach { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SageLight)
                            .border(1.dp, Line, RoundedCornerShape(50))
                            .clickable { name = suggestion }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(suggestion, style = MaterialTheme.typography.labelMedium, color = Forest)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "حفظ العلامة",
                onClick = {
                    val clean = name.trim()
                    if (clean.isNotEmpty()) {
                        onAdd(clean)
                        name = ""
                    }
                },
                enabled = name.isNotBlank(),
                icon = Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    renaming?.let { bookmark ->
        RenameBookmarkDialog(
            initialName = bookmark.name,
            onDismiss = { renaming = null },
            onConfirm = { newName ->
                onRename(bookmark.id, newName)
                renaming = null
            },
        )
    }
    deleting?.let { bookmark ->
        DeleteBookmarkDialog(
            name = bookmark.name,
            onDismiss = { deleting = null },
            onConfirm = {
                onDelete(bookmark.id)
                deleting = null
            },
        )
    }
}

@Composable
private fun BookmarkRow(
    bookmark: BookmarkEntity,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SageLight)
            .clickable(onClick = onOpen)
            .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(GoldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bookmark.name,
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "صفحة ${ArabicText.digits(bookmark.page)} • ${bookmark.surahName}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
        RoundIconButton(
            icon = Icons.Rounded.Edit,
            contentDescription = "إعادة التسمية",
            onClick = onRename,
            container = Paper,
            tint = Forest,
            size = 38.dp,
            iconSize = 18.dp,
        )
        Spacer(Modifier.width(6.dp))
        RoundIconButton(
            icon = Icons.Rounded.DeleteOutline,
            contentDescription = "حذف",
            onClick = onDelete,
            container = Color(0xFFFBE9E7),
            tint = ErrorRed,
            size = 38.dp,
            iconSize = 18.dp,
        )
    }
}

@Composable
private fun PageJumpDialog(total: Int, onDismiss: () -> Unit, onGo: (Int) -> Unit) {
    var value by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val page = ArabicText.toWesternDigits(value.trim()).toIntOrNull()
        if (page == null || page !in 1..total) {
            error = "أدخل رقمًا صحيحًا بين ١ و${ArabicText.digits(total)}"
        } else {
            onGo(page)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(26.dp),
        title = { Text("الانتقال إلى صفحة", style = MaterialTheme.typography.titleLarge, color = Ink) },
        text = {
            Column {
                Text(
                    "أدخل رقم الصفحة من ١ إلى ${ArabicText.digits(total)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = { input ->
                        value = input.filter { it.isDigit() || it in '٠'..'٩' || it in '۰'..'۹' }.take(3)
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        color = Forest,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                    ),
                    placeholder = {
                        Text(
                            "٢٩٣",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Muted.copy(alpha = 0.5f),
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { submit() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Forest,
                        unfocusedBorderColor = Line,
                        cursorColor = Forest,
                        focusedTextColor = Forest,
                        unfocusedTextColor = Forest,
                        focusedContainerColor = SageLight,
                        unfocusedContainerColor = SageLight,
                    ),
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { submit() }, enabled = value.isNotBlank()) {
                Text("انتقال", color = Forest, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = Muted) }
        },
    )
}
