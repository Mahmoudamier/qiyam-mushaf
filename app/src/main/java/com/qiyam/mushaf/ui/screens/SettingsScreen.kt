package com.qiyam.mushaf.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiyam.mushaf.BuildConfig
import com.qiyam.mushaf.data.NavMode
import com.qiyam.mushaf.data.ReadingMode
import com.qiyam.mushaf.ui.QiyamViewModel
import com.qiyam.mushaf.ui.components.GoldRule
import com.qiyam.mushaf.ui.components.QiyamTopBar
import com.qiyam.mushaf.ui.theme.Cream
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageDeep
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText

@Composable
fun SettingsScreen(
    viewModel: QiyamViewModel,
    onBack: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }
    var notifDenied by remember { mutableStateOf(false) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifDenied = !granted
        if (granted) viewModel.setAlarmEnabled(true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        QiyamTopBar(
            title = "الإعدادات",
            subtitle = "خصص تجربة القراءة كما يناسبك",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item(key = "reading") {
                SettingsGroup("القراءة") {
                    SettingsCard {
                        SwitchRow(
                            title = "حفظ آخر موضع تلقائيًا",
                            subtitle = "يحفظ الصفحة التي تصل إليها دون الحاجة إلى زر يدوي",
                            checked = settings.autoSave,
                            onCheckedChange = viewModel::setAutoSave,
                        )
                        RowDivider()
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("طريقة التنقل بين الصفحات", style = MaterialTheme.typography.titleSmall, color = Ink)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "اختر كيف تريد تقليب صفحات المصحف",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                            Spacer(Modifier.height(12.dp))
                            NavModeSelector(selected = settings.navMode, onSelect = viewModel::setNavMode)
                        }
                        RowDivider()
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("طريقة عرض الصفحات", style = MaterialTheme.typography.titleSmall, color = Ink)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "تقليب يمينًا وشمالًا كالكتاب، أو صفحات متواصلة تحت بعضها تنزلق معك",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                            Spacer(Modifier.height(12.dp))
                            ReadingModeSelector(selected = settings.readingMode, onSelect = viewModel::setReadingMode)
                        }
                    }
                }
            }
            item(key = "alarm") {
                SettingsGroup("منبّه قيام الليل") {
                    SettingsCard {
                        SwitchRow(
                            title = "منبّه قيام الليل",
                            subtitle = "تنبيه يومي بلطف في الوقت الذي تختاره",
                            checked = settings.alarmEnabled,
                            onCheckedChange = { on ->
                                if (on) {
                                    if (Build.VERSION.SDK_INT >= 33) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        viewModel.setAlarmEnabled(true)
                                    }
                                } else {
                                    viewModel.setAlarmEnabled(false)
                                }
                            },
                        )
                        RowDivider()
                        LinkRow(
                            icon = Icons.Rounded.AccessTime,
                            title = "وقت المنبّه",
                            subtitle = formatArabicTime(settings.alarmHour, settings.alarmMinute),
                            onClick = { showTimePicker = true },
                        )
                        if (notifDenied) {
                            Text(
                                text = "لن يصلك تنبيه المنبّه لأن إذن الإشعارات مرفوض — اسمح به من إعدادات التطبيق في نظام الهاتف.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
            item(key = "night") {
                SettingsGroup("القراءة أثناء القيام") {
                    SettingsCard {
                        Text(
                            text = "طوال فتح المصحف تبقى الشاشة مضاءة وحجم الصفحة ثابت ١٠٠٪ وسطوع الهاتف كما هو. أثناء الصلاة قلّب الصفحة بأقل حركة مقصودة: سحب يمينًا للتالية ويسارًا للسابقة، أو اضغط زرّي الصوت في الهاتف — دون أن تظهر الأدوات. اللمس وحده لا يقلّب الصفحة أبدًا؛ المس الصفحة مرة لإظهار الأدوات ومرة لإخفائها.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft,
                            lineHeight = 24.sp,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
            item(key = "bookmarks") {
                SettingsGroup("العلامات المرجعية") {
                    SettingsCard {
                        LinkRow(
                            icon = Icons.Rounded.Bookmark,
                            title = "إدارة العلامات المرجعية",
                            subtitle = if (bookmarks.isEmpty()) "لا توجد علامات محفوظة"
                            else "${ArabicText.digits(bookmarks.size)} علامة محفوظة",
                            onClick = onOpenBookmarks,
                        )
                    }
                }
            }
            item(key = "about") {
                SettingsGroup("عن التطبيق") {
                    SettingsCard {
                        LinkRow(
                            icon = Icons.Rounded.Info,
                            title = "عن قيام ومصدر المصحف",
                            subtitle = "الإصدار ${ArabicText.digits(BuildConfig.VERSION_NAME)} • البيانات والتراخيص",
                            onClick = onOpenAbout,
                        )
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        AlarmTimePickerDialog(
            initialHour = settings.alarmHour,
            initialMinute = settings.alarmMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                viewModel.setAlarmTime(hour, minute)
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GoldRule(width = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = Forest, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(24.dp)),
    ) {
        content()
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Line.copy(alpha = 0.75f))
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val state = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(28.dp),
        title = { Text("وقت منبّه قيام الليل", style = MaterialTheme.typography.titleLarge, color = Ink) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "اختر وقت التنبيه اليومي لقيام الليل",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                Spacer(Modifier.height(12.dp))
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("حفظ", color = Forest, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = Muted) }
        },
    )
}

/** Formats a 24h time in Arabic digits with a صباحًا/مساءً suffix, e.g. «٣:٠٠ صباحًا». */
private fun formatArabicTime(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val suffix = if (hour < 12) "صباحًا" else "مساءً"
    val mm = minute.toString().padStart(2, '0')
    return "${ArabicText.digits(h12.toString())}:${ArabicText.digits(mm)} $suffix"
}

@Composable
private fun ReadingModeSelector(selected: ReadingMode, onSelect: (ReadingMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SageLight)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ReadingMode.entries.forEach { mode ->
            val active = mode == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) Forest else Color.Transparent)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Paper else InkSoft,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun NavModeSelector(selected: NavMode, onSelect: (NavMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SageLight)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NavMode.entries.forEach { mode ->
            val active = mode == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) Forest else Color.Transparent)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Paper else InkSoft,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun LinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Sage),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Forest, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Icon(
            Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = Muted.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp),
        )
    }
}
