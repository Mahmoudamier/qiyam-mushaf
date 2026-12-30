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
import com.qiyam.mushaf.util.PageTurn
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
    // A hizb session stays inside its own pages: it starts at the hizb's first page and ends at
    // its last page instead of continuing into the next hizb.
    val bounded = endPage in initialPage..total
    val sessionStart = initialPage
    val sessionEnd = if (bounded) endPage else total
    val firstIndex = if (bounded) sessionStart - 1 else 0
    val lastIndex = sessionEnd - 1
    val sessionCount = sessionEnd - sessionStart + 1
    val pagerState = rememberPagerState(initialPage = initialPage - 1, pageCount = { total })
    val scope = rememberCoroutineScope()

    var controlsVisible by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }
    var showDisplaySheet by remember { mutableStateOf(false) }
    var showBookmarkSheet by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showCompletion by remember { mutableStateOf(false) }
    val sheetOpen = showDisplaySheet || showBookmarkSheet || showJumpDialog

    val currentIndex = pagerState.currentPage.coerceIn(0, total - 1)
    val currentPage = data.page(currentIndex + 1)
    val pageBookmarks = remember(bookmarks, currentPage.n) { bookmarks.filter { it.page == currentPage.n } }
    // The page is always shown at 100%: its size suits the eye and needs no control.
    val swipeEnabled = settings.navMode != NavMode.BUTTONS
    // Edge taps and the volume keys turn the page with the least possible movement while praying;
    // they follow the same availability as swiping (off in buttons-only mode).
    val edgeTapEnabled = swipeEnabled
    val sheetOpenNow by rememberUpdatedState(sheetOpen)
    val edgeTapNow by rememberUpdatedState(edgeTapEnabled)

    fun wake() {
        tick++
        if (!controlsVisible) controlsVisible = true
    }

    // ---- Persist last read + record today's session when a page settles ----
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.distinctUntilChanged().collect { index ->
            viewModel.onPageViewed(index + 1)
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

    // ---- Immersive system bars while controls are hidden ----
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

    // ---- Keep screen on ----
    DisposableEffect(window, settings.keepScreenOn) {
        if (window != null) {
            if (settings.keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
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
        scope.launch { pagerState.animateScrollToPage(target) }
    }

    /**
     * Turns one page silently — for edge taps and volume keys while praying. It never shows the
     * controls (they stay hidden if they were hidden, and only their hide timer restarts), and it
     * answers with a soft haptic tick so the turn is felt without looking away from the mushaf.
     */
    fun turnPageSilently(delta: Int): Boolean {
        if (pagerState.isScrollInProgress) return false
        val target = pagerState.currentPage + delta
        if (target !in firstIndex..lastIndex) {
            if (bounded && delta > 0 && pagerState.currentPage == lastIndex) showCompletion = true
            return false
        }
        if (controlsVisible) tick++
        scope.launch {
            pagerState.animateScrollToPage(
                page = target,
                animationSpec = tween(durationMillis = SNAP_MS, easing = FastOutSlowInEasing),
            )
        }
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        return true
    }

    // ---- Volume keys turn the page while reading (handled in MainActivity.dispatchKeyEvent) ----
    DisposableEffect(Unit) {
        ReaderVolumeKeys.handler = { delta ->
            if (!sheetOpenNow && edgeTapNow) turnPageSilently(delta) else false
        }
        onDispose { ReaderVolumeKeys.handler = null }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PagePaperEdge)
            .pointerInput(Unit) {
                // A tap on the page: on an edge it turns the page (the least movement possible
                // while standing in prayer), in the centre it toggles the controls. detectTapGestures
                // ignores anything that became a swipe, so turning a page never pops the controls up.
                detectTapGestures(onTap = { offset ->
                    if (sheetOpenNow) return@detectTapGestures
                    val delta = if (edgeTapNow) {
                        PageTurn.forEdgeTap(offset.x / size.width.coerceAtLeast(1))
                    } else {
                        0
                    }
                    if (delta != 0) {
                        turnPageSilently(delta)
                    } else if (controlsVisible) {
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
        // The pager is driven by pageTurnGesture below, which turns the page on a short, light
        // swipe (12 % of the width or a quick flick) instead of asking for half the screen.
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
                    text = "أتممتَ الحزب ${ArabicText.digits(currentPage.hizb)} — تقبّل الله منك",
                    style = MaterialTheme.typography.titleSmall,
                    color = Paper,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }

        // ---------------- Edge hints: shown only with the controls, to teach the edge taps ----------------
        AnimatedVisibility(
            visible = controlsVisible && edgeTapEnabled,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Like turning a physical Arabic book rightwards: the right edge brings the next page.
            EdgeHint(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "الصفحة التالية — المس الحافة اليمنى",
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp),
            )
            EdgeHint(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "الصفحة السابقة — المس الحافة اليسرى",
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp),
            )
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
                Spacer(Modifier.width(8.dp))
                FloatingCircleButton(
                    icon = Icons.Rounded.Tune,
                    contentDescription = "إعدادات القراءة",
                    onClick = {
                        wake()
                        showDisplaySheet = true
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
                        text = if (bounded) {
                            "الحزب ${ArabicText.digits(currentPage.hizb)} • صفحة ${ArabicText.digits(currentPage.n - sessionStart + 1)} من ${ArabicText.digits(sessionCount)} في هذا الحزب"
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

    if (showDisplaySheet) {
        DisplaySheet(
            settings = settings,
            onKeepScreenOn = viewModel::setKeepScreenOn,
            onDismiss = {
                showDisplaySheet = false
                tick++
            },
        )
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

/** A quiet chevron on a page edge, hinting that tapping there turns the page. Purely visual: it consumes no touches. */
@Composable
private fun EdgeHint(icon: ImageVector, contentDescription: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Paper.copy(alpha = 0.55f))
            .border(1.dp, Line.copy(alpha = 0.45f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Forest.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun FloatingCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Forest,
    size: Dp = 46.dp,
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
            .size(46.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplaySheet(
    settings: com.qiyam.mushaf.data.AppSettings,
    onKeepScreenOn: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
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
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("القراءة", style = MaterialTheme.typography.titleLarge, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text("اضبط القراءة كما يريحك", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                RoundIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "إغلاق",
                    onClick = onDismiss,
                    container = SageLight,
                    tint = InkSoft,
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SageLight)
                    .clickable { onKeepScreenOn(!settings.keepScreenOn) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Sage),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = Forest, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("إبقاء الشاشة مضاءة", style = MaterialTheme.typography.titleSmall, color = Ink)
                    Text("لا تنطفئ الشاشة أثناء القراءة", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Switch(
                    checked = settings.keepScreenOn,
                    onCheckedChange = onKeepScreenOn,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Paper,
                        checkedTrackColor = Forest,
                        checkedBorderColor = Forest,
                        uncheckedThumbColor = Paper,
                        uncheckedTrackColor = SageDeep,
                        uncheckedBorderColor = SageDeep,
                    ),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "تختفي أدوات التحكم تلقائيًا بعد فترة من عدم اللمس لتبقى الصفحة وحدها. أثناء الصلاة يمكنك تقليب الصفحة بأقل حركة: المس الحافة اليمنى للصفحة التالية أو اليسرى للسابقة، أو اسحب يمينًا للصفحة التالية ويسارًا للسابقة كتقليب الكتاب، أو اضغط زرّي الصوت في الهاتف (الأسفل للتالية والأعلى للسابقة) — دون أن تظهر الأدوات. اضغط وسط الصفحة لإظهار الأدوات أو إخفائها. حجم الصفحة ثابت ١٠٠٪ وسطوع الشاشة هو سطوع هاتفك نفسه.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                lineHeight = 18.sp,
            )
        }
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
