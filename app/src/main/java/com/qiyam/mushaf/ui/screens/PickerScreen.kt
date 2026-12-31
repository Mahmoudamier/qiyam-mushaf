package com.qiyam.mushaf.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiyam.mushaf.data.QuranData
import com.qiyam.mushaf.ui.QiyamViewModel
import com.qiyam.mushaf.ui.components.PrimaryButton
import com.qiyam.mushaf.ui.components.QiyamTopBar
import com.qiyam.mushaf.ui.components.ScreenLoading
import com.qiyam.mushaf.ui.theme.Cream
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.GoldSoft
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText

private data class PickerTab(val key: String, val label: String)

private data class PickItem(
    val key: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val page: Int,
    val gold: Boolean,
    val endPage: Int = 0,
    /** Bounded-session kind passed to the reader: 1 = hizb, 2 = juz, 0 = open. */
    val kind: Int = 0,
)

// Juz beside hizb at the top (the two the worshipper reaches for most in qiyam), then the rest.
private val pickerTabs = listOf(
    PickerTab("juz", "الأجزاء"),
    PickerTab("hizb", "الأحزاب"),
    PickerTab("surah", "السور"),
    PickerTab("rub", "الأرباع"),
    PickerTab("page", "الصفحة"),
)

private val juzNames = listOf(
    "الجزء الأول", "الجزء الثاني", "الجزء الثالث", "الجزء الرابع", "الجزء الخامس",
    "الجزء السادس", "الجزء السابع", "الجزء الثامن", "الجزء التاسع", "الجزء العاشر",
    "الجزء الحادي عشر", "الجزء الثاني عشر", "الجزء الثالث عشر", "الجزء الرابع عشر", "الجزء الخامس عشر",
    "الجزء السادس عشر", "الجزء السابع عشر", "الجزء الثامن عشر", "الجزء التاسع عشر", "الجزء العشرون",
    "الجزء الحادي والعشرون", "الجزء الثاني والعشرون", "الجزء الثالث والعشرون", "الجزء الرابع والعشرون", "الجزء الخامس والعشرون",
    "الجزء السادس والعشرون", "الجزء السابع والعشرون", "الجزء الثامن والعشرون", "الجزء التاسع والعشرون", "الجزء الثلاثون",
)

@Composable
fun PickerScreen(
    viewModel: QiyamViewModel,
    initialTab: String,
    onBack: () -> Unit,
    onOpenPage: (Int, Int, Int) -> Unit,
) {
    val quran by viewModel.quran.collectAsStateWithLifecycle()
    val lastReadState by viewModel.lastReadState.collectAsStateWithLifecycle()
    val lastPage = (lastReadState as? com.qiyam.mushaf.ui.LastReadState.Present)?.data?.page
    val data = quran ?: run {
        ScreenLoading()
        return
    }
    var selected by rememberSaveable {
        mutableStateOf(initialTab.takeIf { key -> pickerTabs.any { it.key == key } } ?: "juz")
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        QiyamTopBar(
            title = "بدء قراءة جديدة",
            subtitle = "اختر نقطة البداية ثم ابدأ القراءة",
            onBack = onBack,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(pickerTabs, key = { it.key }) { tab ->
                TabPill(tab = tab, selected = selected == tab.key, onClick = {
                    if (selected != tab.key) {
                        selected = tab.key
                    }
                })
            }
        }
        Spacer(Modifier.height(6.dp))

        if (selected == "page") {
            PageJumpContent(total = data.meta.pages, lastPage = lastPage, onOpenPage = { page -> onOpenPage(page, 0, 0) })
        } else {
            // Each tab starts its list at the top again instead of inheriting another tab's scroll.
            androidx.compose.runtime.key(selected) {
                val listState = rememberLazyListState()
                var query by rememberSaveable { mutableStateOf("") }
                val allItems = remember(selected, data) { buildItems(selected, data) }
                val items = if (selected == "surah" && query.isNotBlank()) {
                    val q = normalizeArabic(query)
                    allItems.filter { normalizeArabic(it.title).contains(q) }
                } else {
                    allItems
                }
                if (selected == "surah") {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                        singleLine = true,
                        placeholder = { Text("ابحث باسم السورة… مثال: البقرة", color = Muted.copy(alpha = 0.65f)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = Muted, modifier = Modifier.size(20.dp))
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Forest,
                            unfocusedBorderColor = Line,
                            cursorColor = Forest,
                            focusedTextColor = Ink,
                            unfocusedTextColor = Ink,
                            focusedContainerColor = Paper,
                            unfocusedContainerColor = Paper,
                        ),
                    )
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "hint") {
                        Text(
                            text = hintFor(selected, items.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                    if (items.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "لا نتائج مطابقة لبحثك — جرّب اسمًا آخر.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Muted,
                                modifier = Modifier.padding(vertical = 18.dp),
                            )
                        }
                    }
                    itemsIndexed(items, key = { _, item -> item.key }) { _, item ->
                        PickRow(item = item, onClick = { onOpenPage(item.page, item.endPage, item.kind) })
                    }
                }
            }
        }
    }
}

private fun hintFor(tab: String, count: Int): String = when (tab) {
    "surah" -> "السور مرتبة حسب ترتيب المصحف — اضغط على السورة لبدء القراءة من أولها."
    "juz" -> "الأجزاء الثلاثون — اضغط على الجزء لقراءته كاملًا من بدايته إلى نهايته، دون أن يكمل بعده."
    "hizb" -> "الأحزاب الستون — اضغط على الحزب لقراءته كاملًا من بدايته إلى نهايته، دون أن يكمل بعده."
    else -> "أرباع الأحزاب الـ٢٤٠ — اضغط على الربع لقراءته كاملًا من بدايته إلى نهايته، دون أن يكمل بعده."
}

/** Loose Arabic matching for surah search: unify alefs/taa marbuta/alif maqsura, drop marks. */
private fun normalizeArabic(s: String): String =
    s.map {
        when (it) {
            'إ', 'أ', 'آ' -> 'ا'
            'ة' -> 'ه'
            'ى' -> 'ي'
            else -> it
        }
    }.joinToString("").replace(Regex("[\\u064B-\\u0652\\u0640]"), "").trim()

/** Arabic plural for a page count: ١ صفحة، ٢ صفحتان، ٣–١٠ صفحات، ١١ فأكثر صفحة. */
private fun pagesWord(count: Int): String = when (count) {
    1 -> "صفحة"
    2 -> "صفحتان"
    in 3..10 -> "صفحات"
    else -> "صفحة"
}

private fun buildItems(tab: String, data: QuranData): List<PickItem> = when (tab) {
    "surah" -> data.surahs.mapIndexed { index, s ->
        val endPage = if (index < data.surahs.lastIndex) data.surahs[index + 1].startPage - 1 else data.pages.size
        PickItem(
            key = "s${s.n}",
            badge = ArabicText.digits(s.n),
            title = s.name,
            subtitle = "${s.revelation} • ${ArabicText.digits(s.ayahs)} آية • صفحة ${ArabicText.digits(s.startPage)}–${ArabicText.digits(endPage)}",
            page = s.startPage,
            gold = false,
        )
    }

    "juz" -> data.juz.mapIndexed { index, j ->
        val endPage = if (index < data.juz.lastIndex) data.juz[index + 1].page - 1 else data.pages.size
        val count = endPage - j.page + 1
        PickItem(
            key = "j${j.n}",
            badge = ArabicText.digits(j.n),
            title = juzNames.getOrElse(j.n - 1) { "الجزء ${ArabicText.digits(j.n)}" },
            subtitle = "يبدأ من ${j.surahName} • الآية ${ArabicText.digits(j.ayah)} • من صفحة ${ArabicText.digits(j.page)} إلى ${ArabicText.digits(endPage)} (${ArabicText.digits(count)} ${pagesWord(count)})",
            page = j.page,
            gold = true,
            endPage = endPage,
            kind = 2,
        )
    }

    "hizb" -> data.hizb.mapIndexed { index, h ->
        val endPage = if (index < data.hizb.lastIndex) data.hizb[index + 1].page - 1 else data.pages.size
        val count = endPage - h.page + 1
        PickItem(
            key = "h${h.n}",
            badge = ArabicText.digits(h.n),
            title = "الحزب ${ArabicText.digits(h.n)}",
            subtitle = "${h.surahName} • الآية ${ArabicText.digits(h.ayah)} • الجزء ${ArabicText.digits(h.juz)} • من صفحة ${ArabicText.digits(h.page)} إلى ${ArabicText.digits(endPage)} (${ArabicText.digits(count)} ${pagesWord(count)})",
            page = h.page,
            gold = true,
            endPage = endPage,
            kind = 1,
        )
    }

    else -> data.rub.mapIndexed { index, r ->
        val endPage = if (index < data.rub.lastIndex) data.rub[index + 1].page - 1 else data.pages.size
        val count = endPage - r.page + 1
        PickItem(
            key = "r${r.n}",
            badge = ArabicText.digits(r.n),
            title = "الربع ${ArabicText.digits(r.n)}",
            subtitle = "${r.surahName} • الآية ${ArabicText.digits(r.ayah)} • الحزب ${ArabicText.digits(r.hizb)} • من صفحة ${ArabicText.digits(r.page)} إلى ${ArabicText.digits(endPage)} (${ArabicText.digits(count)} ${pagesWord(count)})",
            page = r.page,
            gold = true,
            endPage = endPage,
            kind = 3,
        )
    }
}

@Composable
private fun TabPill(tab: PickerTab, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) Forest else Paper)
            .border(1.dp, if (selected) Forest else Line, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Paper else InkSoft,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun PickRow(item: PickItem, onClick: () -> Unit) {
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
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (item.gold) GoldSoft else Sage),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = item.badge,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (item.gold) GoldDeep else Forest,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(SageLight)
                .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
            Text(
                text = "صفحة ${ArabicText.digits(item.page)}",
                style = MaterialTheme.typography.labelSmall,
                color = Forest,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun JumpChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SageLight)
            .border(1.dp, Line, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Forest, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PageJumpContent(total: Int, lastPage: Int?, onOpenPage: (Int) -> Unit) {
    var value by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    fun submit() {
        val page = ArabicText.toWesternDigits(value.trim()).toIntOrNull()
        if (page == null || page !in 1..total) {
            error = "أدخل رقمًا صحيحًا بين ١ و${ArabicText.digits(total)}"
            return
        }
        error = null
        keyboard?.hide()
        focus.clearFocus()
        onOpenPage(page)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Paper)
                .border(1.dp, Line, RoundedCornerShape(26.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(54.dp).clip(CircleShape).background(GoldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("انتقل إلى صفحة", style = MaterialTheme.typography.headlineSmall, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "أدخل رقم الصفحة من ١ إلى ${ArabicText.digits(total)}",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(16.dp))
            TextField(
                value = value,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it in '٠'..'٩' || it in '۰'..'۹' }.take(3)
                    value = filtered
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = Forest,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                ),
                placeholder = {
                    Text(
                        "مثال: ٢٩٣",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        color = Muted.copy(alpha = 0.55f),
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SageLight,
                    unfocusedContainerColor = SageLight,
                    disabledContainerColor = SageLight,
                    focusedIndicatorColor = Forest,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = Forest,
                    focusedTextColor = Forest,
                    unfocusedTextColor = Forest,
                ),
            )
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "فتح الصفحة",
                onClick = { submit() },
                enabled = value.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "يمكنك إدخال الرقم بالأرقام العربية أو الإنجليزية.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                JumpChip("أول المصحف ١") { onOpenPage(1) }
                if (lastPage != null) {
                    JumpChip("آخر موضع: صفحة ${ArabicText.digits(lastPage)}") { onOpenPage(lastPage) }
                }
                JumpChip("آخر المصحف ${ArabicText.digits(total)}") { onOpenPage(total) }
            }
        }
    }
}
