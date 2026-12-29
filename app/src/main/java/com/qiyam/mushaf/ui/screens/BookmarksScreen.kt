package com.qiyam.mushaf.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiyam.mushaf.data.BookmarkEntity
import com.qiyam.mushaf.ui.QiyamViewModel
import com.qiyam.mushaf.ui.components.DeleteBookmarkDialog
import com.qiyam.mushaf.ui.components.PrimaryButton
import com.qiyam.mushaf.ui.components.QiyamTopBar
import com.qiyam.mushaf.ui.components.RenameBookmarkDialog
import com.qiyam.mushaf.ui.components.RoundIconButton
import com.qiyam.mushaf.ui.theme.Cream
import com.qiyam.mushaf.ui.theme.ErrorRed
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.GoldSoft
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText

@Composable
fun BookmarksScreen(
    viewModel: QiyamViewModel,
    onBack: () -> Unit,
    onOpenPage: (Int) -> Unit,
) {
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    var renaming by remember { mutableStateOf<BookmarkEntity?>(null) }
    var deleting by remember { mutableStateOf<BookmarkEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        QiyamTopBar(
            title = "العلامات المرجعية",
            subtitle = if (bookmarks.isEmpty()) "لا توجد علامات محفوظة"
            else "${ArabicText.digits(bookmarks.size)} علامة محفوظة",
            onBack = onBack,
        )
        if (bookmarks.isEmpty()) {
            EmptyBookmarks()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "hint") {
                    Text(
                        text = "العلامات مستقلة تمامًا عن آخر موضع قراءة؛ تحديث الأخير لا يغيّر علاماتك.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                items(bookmarks, key = { it.id }) { bookmark ->
                    BookmarkCard(
                        bookmark = bookmark,
                        onOpen = { onOpenPage(bookmark.page) },
                        onRename = { renaming = bookmark },
                        onDelete = { deleting = bookmark },
                    )
                }
            }
        }
    }

    renaming?.let { bookmark ->
        RenameBookmarkDialog(
            initialName = bookmark.name,
            onDismiss = { renaming = null },
            onConfirm = { name ->
                viewModel.renameBookmark(bookmark.id, name)
                renaming = null
            },
        )
    }
    deleting?.let { bookmark ->
        DeleteBookmarkDialog(
            name = bookmark.name,
            onDismiss = { deleting = null },
            onConfirm = {
                viewModel.deleteBookmark(bookmark.id)
                deleting = null
            },
        )
    }
}

@Composable
private fun BookmarkCard(
    bookmark: BookmarkEntity,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(GoldSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${bookmark.surahName} • صفحة ${ArabicText.digits(bookmark.page)} • الجزء ${ArabicText.digits(bookmark.juz)} • الحزب ${ArabicText.digits(bookmark.hizb)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PrimaryButton(
                text = "الانتقال إلى الموضع",
                onClick = onOpen,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            RoundIconButton(
                icon = Icons.Rounded.Edit,
                contentDescription = "إعادة التسمية",
                onClick = onRename,
                container = Sage,
                tint = Forest,
            )
            Spacer(Modifier.width(8.dp))
            RoundIconButton(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = "حذف",
                onClick = onDelete,
                container = Color(0xFFFBE9E7),
                tint = ErrorRed,
            )
        }
        if (bookmark.createdAt > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "أُضيفت في ${ArabicText.formatDate(bookmark.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun EmptyBookmarks() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(SageLight),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldDeep, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("لا توجد علامات محفوظة", style = MaterialTheme.typography.headlineSmall, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "من داخل المصحف اضغط أيقونة العلامة أعلى الصفحة لحفظ الموضع الحالي، ثم سمِّه باسم تختاره وارجع إليه في أي وقت.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted,
            textAlign = TextAlign.Center,
        )
    }
}
