package com.qiyam.mushaf.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiyam.mushaf.data.BookmarkEntity
import com.qiyam.mushaf.data.HizbCompletion
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.ui.LastReadState
import com.qiyam.mushaf.ui.QiyamViewModel
import com.qiyam.mushaf.ui.SessionStats
import com.qiyam.mushaf.ui.components.BrandMark
import com.qiyam.mushaf.ui.components.RoundIconButton
import com.qiyam.mushaf.BuildConfig
import com.qiyam.mushaf.ui.components.ScreenLoading
import com.qiyam.mushaf.ui.components.SectionHeader
import com.qiyam.mushaf.ui.components.UpdateAvailableDialog
import com.qiyam.mushaf.ui.theme.AmiriDisplay
import com.qiyam.mushaf.ui.theme.Cream
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.ForestDeep
import com.qiyam.mushaf.ui.theme.ForestMid
import com.qiyam.mushaf.ui.theme.Gold
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.GoldSoft
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageDeep
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.LatestRelease
import com.qiyam.mushaf.util.UpdateChecker
import java.time.LocalDate

@Composable
fun HomeScreen(
    viewModel: QiyamViewModel,
    onContinue: (Int) -> Unit,
    onStart: (String) -> Unit,
    onOpenSession: (Int, Int, Int) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val quran by viewModel.quran.collectAsStateWithLifecycle()
    val lastReadState by viewModel.lastReadState.collectAsStateWithLifecycle()
    val lastHizbDone by viewModel.lastHizbDone.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val data = quran ?: run {
        ScreenLoading()
        return
    }

    var updateRelease by remember { mutableStateOf<LatestRelease?>(null) }
    val appContext = LocalContext.current.applicationContext
    LaunchedEffect(Unit) {
        updateRelease = UpdateChecker.check(appContext, BuildConfig.VERSION_NAME)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
    ) {
        item(key = "header") {
            HomeHeader(onOpenSettings = onOpenSettings)
        }
        item(key = "hero") {
            Spacer(Modifier.height(18.dp))
            HeroCard(state = lastReadState, quran = data, onContinue = onContinue, onStart = onStart)
        }
        item(key = "last_hizb") {
            Spacer(Modifier.height(14.dp))
            LastHizbCard(
                completion = lastHizbDone,
                quran = data,
                onOpen = { hizb -> onOpenSession(data.hizbStartPage(hizb), data.hizbEndPage(hizb), 1) },
                onStartHizb = { onStart("hizb") },
            )
        }
        item(key = "start_header") {
            Spacer(Modifier.height(28.dp))
            SectionHeader(title = "بدء قراءة جديدة", subtitle = "اختر نقطة البداية المناسبة لك")
        }
        item(key = "start_grid") {
            Spacer(Modifier.height(12.dp))
            StartGrid(onStart = onStart)
        }
        item(key = "bookmarks") {
            Spacer(Modifier.height(28.dp))
            BookmarksSection(
                bookmarks = bookmarks,
                onOpenBookmarks = onOpenBookmarks,
                onOpenBookmark = { onContinue(it.page) },
            )
        }
        item(key = "footer") {
            Spacer(Modifier.height(26.dp))
            Text(
                text = "مصحف المدينة النبوية • رواية حفص عن عاصم",
                style = MaterialTheme.typography.labelSmall,
                color = Muted.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    updateRelease?.let { release ->
        UpdateAvailableDialog(release = release, onDismiss = { updateRelease = null })
    }
}

@Composable
private fun HomeHeader(onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark(size = 46.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "قيام",
                fontFamily = AmiriDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                color = Forest,
            )
            Text(
                text = "مصحف قيام الليل",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        RoundIconButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "الإعدادات",
            onClick = onOpenSettings,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(
    state: LastReadState,
    quran: QuranData,
    onContinue: (Int) -> Unit,
    onStart: (String) -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(ForestMid, Forest, ForestDeep))),
    ) {
        // Quiet geometric halo in the corner: a nod to mushaf illumination without clutter.
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.06f, size.height * 0.02f)
            for (i in 1..5) {
                drawCircle(
                    color = Gold.copy(alpha = 0.07f),
                    radius = size.width * 0.085f * i,
                    center = center,
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
            drawCircle(
                color = Gold.copy(alpha = 0.05f),
                radius = size.width * 0.20f,
                center = Offset(size.width * 0.96f, size.height * 1.02f),
            )
        }

        Column(modifier = Modifier.padding(22.dp)) {
            when (state) {
                LastReadState.Loading -> {
                    HeroLabel("آخر موضع قراءة")
                    Spacer(Modifier.height(16.dp))
                    Text("جارٍ استعادة آخر موضع…", style = MaterialTheme.typography.titleLarge, color = Paper)
                }

                LastReadState.None -> {
                    HeroLabel("أهلًا بك في قيام")
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "ابدأ رحلتك مع القرآن",
                        fontFamily = AmiriDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 31.sp,
                        lineHeight = 42.sp,
                        color = Paper,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "اختر سورة أو جزءًا أو حزبًا وابدأ القراءة، وسنحفظ آخر موضع وصلت إليه تلقائيًا.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Paper.copy(alpha = 0.78f),
                    )
                    Spacer(Modifier.height(18.dp))
                    HeroButton(text = "بدء القراءة", onClick = { onStart("surah") })
                }

                is LastReadState.Present -> {
                    val r = state.data
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeroLabel("آخر موضع قراءة")
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = r.surahName,
                        fontFamily = AmiriDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 40.sp,
                        lineHeight = 50.sp,
                        color = Paper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroChip("صفحة ${ArabicText.digits(r.page)}", highlight = true)
                        HeroChip("الآية ${ArabicText.digits(r.ayah)}")
                        HeroChip("الجزء ${ArabicText.digits(r.juz)}")
                        HeroChip("الحزب ${ArabicText.digits(r.hizb)}")
                    }
                    Spacer(Modifier.height(20.dp))
                    HeroButton(text = "متابعة القراءة", onClick = { onContinue(r.page) })
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (r.updatedAt > 0) "آخر قراءة: ${ArabicText.formatDate(r.updatedAt)}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Paper.copy(alpha = 0.55f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroLabel(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Gold.copy(alpha = 0.20f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = GoldSoft,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun HeroChip(text: String, highlight: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlight) Gold else Paper.copy(alpha = 0.13f))
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) ForestDeep else Paper.copy(alpha = 0.92f),
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun HeroButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Paper, contentColor = Forest),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * "آخر حزب أتممته": the last hizb finished in a bounded hizb/juz session, with the page range of
 * the hizb, the date it was finished and progress through the 60 hizbs. Tapping it reopens the
 * hizb as a bounded session; before any hizb is finished it invites the reader to start one.
 */
@Composable
private fun LastHizbCard(
    completion: HizbCompletion?,
    quran: QuranData,
    onOpen: (Int) -> Unit,
    onStartHizb: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    if (completion == null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Paper)
                .border(1.dp, Line, shape)
                .clickable(onClick = onStartHizb)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Sage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Layers, contentDescription = null, tint = Forest, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "آخر حزب أتممته",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldDeep,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text("لم تُتمّ حزبًا بعد", style = MaterialTheme.typography.titleMedium, color = Ink)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "اقرأ أي حزب كاملًا من «بدء قراءة جديدة» وسيظهر هنا آخر حزب أتممته مع عدد الأحزاب التي أتممتها.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = "بدء حزب",
                tint = Muted.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp),
            )
        }
        return
    }

    val hizb = completion.hizb
    val start = quran.hizbStartPage(hizb)
    val end = quran.hizbEndPage(hizb)
    val juz = quran.hizbJuz(hizb)
    val count = completion.completedCount.coerceIn(1, 60)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Paper)
            .border(1.dp, Line, shape)
            .clickable { onOpen(hizb) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(GoldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "آخر حزب أتممته",
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldDeep,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (completion.completedAt > 0) {
                    Text(
                        text = "أُتمّ ${ArabicText.formatDate(completion.completedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "الحزب ${ArabicText.digits(hizb)}",
                fontFamily = AmiriDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                color = Forest,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "الجزء ${ArabicText.digits(juz)} • صفحة ${ArabicText.range(start, end)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(SageDeep),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(count / 60f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Gold),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (count >= 60) {
                    "أتممتَ الستين حزبًا — تقبّل الله منك"
                } else {
                    "أتممتَ ${ArabicText.digits(count)} من ${ArabicText.digits(60)} حزبًا"
                },
                style = MaterialTheme.typography.labelSmall,
                color = Forest,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Sage),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = "فتح الحزب",
                tint = Forest,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun StartGrid(onStart: (String) -> Unit) {    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                title = "جزء",
                subtitle = "٣٠ جزءًا",
                icon = Icons.Rounded.AutoStories,
                modifier = Modifier.weight(1f),
                onClick = { onStart("juz") },
            )
            QuickTile(
                title = "حزب",
                subtitle = "٦٠ حزبًا",
                icon = Icons.Rounded.Layers,
                modifier = Modifier.weight(1f),
                onClick = { onStart("hizb") },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                title = "سورة",
                subtitle = "١١٤ سورة",
                icon = Icons.Rounded.MenuBook,
                modifier = Modifier.weight(1f),
                onClick = { onStart("surah") },
            )
            QuickTile(
                title = "ربع حزب",
                subtitle = "٢٤٠ ربعًا",
                icon = Icons.Rounded.PieChart,
                modifier = Modifier.weight(1f),
                onClick = { onStart("rub") },
            )
        }
        PageTile(onClick = { onStart("page") })
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(Sage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Forest, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Rounded.ChevronLeft,
                contentDescription = null,
                tint = Muted.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
        Spacer(Modifier.height(1.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
private fun PageTile(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(GoldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.StickyNote2, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("صفحة محددة", style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(
                "انتقل مباشرة إلى أي صفحة من ١ إلى ٦٠٤",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
        }
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = Muted.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun BookmarksSection(
    bookmarks: List<BookmarkEntity>,
    onOpenBookmarks: () -> Unit,
    onOpenBookmark: (BookmarkEntity) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader(
                title = "العلامات المرجعية",
                subtitle = if (bookmarks.isEmpty()) "احفظ مواضعك المهمة" else "${ArabicText.digits(bookmarks.size)} علامة محفوظة",
                modifier = Modifier.weight(1f),
            )
            if (bookmarks.isNotEmpty()) {
                TextButton(
                    onClick = onOpenBookmarks,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("عرض الكل", style = MaterialTheme.typography.labelLarge, color = Forest)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (bookmarks.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(SageLight)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(Paper),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("احفظ مواضعك المهمة", style = MaterialTheme.typography.titleSmall, color = Ink)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "من داخل المصحف اضغط أيقونة العلامة لحفظ الموضع الحالي باسم تختاره.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                bookmarks.take(3).forEach { bookmark ->
                    BookmarkPreviewRow(bookmark = bookmark, onClick = { onOpenBookmark(bookmark) })
                }
            }
        }
    }
}

@Composable
private fun BookmarkPreviewRow(bookmark: BookmarkEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(GoldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = bookmark.name,
                style = MaterialTheme.typography.titleSmall,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${bookmark.surahName} • صفحة ${ArabicText.digits(bookmark.page)} • الجزء ${ArabicText.digits(bookmark.juz)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = Muted.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}
