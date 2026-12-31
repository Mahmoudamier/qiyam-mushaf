package com.qiyam.mushaf.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qiyam.mushaf.BuildConfig
import com.qiyam.mushaf.ui.components.BrandMark
import com.qiyam.mushaf.ui.components.GoldRule
import com.qiyam.mushaf.ui.components.QiyamTopBar
import com.qiyam.mushaf.ui.components.UpdateAvailableDialog
import com.qiyam.mushaf.ui.theme.AmiriDisplay
import com.qiyam.mushaf.ui.theme.Cream
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.GoldDeep
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Line
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.ui.theme.Sage
import com.qiyam.mushaf.ui.theme.SageLight
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.LatestRelease
import com.qiyam.mushaf.util.UpdateChecker

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var checkMessage by remember { mutableStateOf<String?>(null) }
    var updateRelease by remember { mutableStateOf<LatestRelease?>(null) }

    fun checkNow() {
        if (checking) return
        checking = true
        checkMessage = null
        scope.launch {
            val release = UpdateChecker.check(context, BuildConfig.VERSION_NAME, force = true)
            checking = false
            if (release != null) {
                updateRelease = release
            } else {
                checkMessage = "أنت على أحدث إصدار — أو تعذّر التحقق دون اتصال بالإنترنت."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        QiyamTopBar(
            title = "عن قيام",
            subtitle = "مصدر المصحف • التراخيص • الخصوصية",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(18.dp),
        ) {
            item(key = "brand") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Paper)
                        .border(1.dp, Line, RoundedCornerShape(28.dp))
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BrandMark(size = 72.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "قيام",
                        fontFamily = AmiriDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        color = Forest,
                    )
                    Text(
                        text = "مصحف قيام الليل",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldDeep,
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldRule(width = 34.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "مصحف متخصص في قراءة القرآن الكريم أثناء صلاة قيام الليل؛ بسيط، هادئ، ويعمل دون إنترنت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(SageLight)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "الإصدار ${ArabicText.digits(BuildConfig.VERSION_NAME)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Forest,
                        )
                    }
                }
            }
            item(key = "updates") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Paper)
                        .border(1.dp, Line, RoundedCornerShape(24.dp))
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Sage),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = Forest, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("التحديثات", style = MaterialTheme.typography.titleMedium, color = Ink)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "يتحقق التطبيق مرة يوميًا من إصدارات GitHub عند توفر الإنترنت، ويُعلمك عند صدور تحديث. القراءة نفسها تعمل دون إنترنت تمامًا.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SageLight)
                            .clickable(enabled = !checking) { checkNow() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (checking) "جارٍ التحقق…" else "التحقق من وجود تحديث الآن",
                            style = MaterialTheme.typography.labelLarge,
                            color = Forest,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (checkMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = checkMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                }
            }
            item(key = "source") {
                InfoCard(
                    title = "مصدر المصحف",
                    icon = Icons.Rounded.MenuBook,
                    rows = listOf(
                        InfoRow(
                            title = "نص المصحف وتخطيط الصفحات",
                            body = "مصحف المدينة النبوية برواية حفص عن عاصم — طبعة مجمع الملك فهد لطباعة المصحف الشريف (KFGQPC V2، طبعة ١٤٢١هـ)، عبر Quranic Universal Library (QUL) من Tarteel.",
                        ),
                        InfoRow(
                            title = "الرسم العثماني وخطوط الصفحات",
                            body = "رموز الكلمات (code_v2) و٦٠٤ خطوط صفحة (خط مستقل لكل صفحة) من موارد المجمع المتاحة عبر QUL وواجهة Quran.com، مخزّنة داخل التطبيق وتُعرض محليًا دون إنترنت.",
                        ),
                        InfoRow(
                            title = "الأجزاء والأحزاب والأرباع",
                            body = "٣٠ جزءًا و٦٠ حزبًا و٢٤٠ ربع حزب، مستخرجة من بيانات المصحف ومطابقة لمواضع التخطيط المعتمد للطبعة.",
                        ),
                        InfoRow(
                            title = "عناوين السور والبسملة",
                            body = "أسماء السور مكتوبة بخط «سُورَةُ …» الخطّي الخاص بعناوين السور من Quran.com، والبسملة بخط Amiri Quran، ويُحيط بها إطار وزخرفة إسلامية (إسليمي) مرسومة داخل التطبيق.",
                        ),
                    ),
                )
            }
            item(key = "licenses") {
                InfoCard(
                    title = "التراخيص والإسناد",
                    icon = Icons.Rounded.Description,
                    rows = listOf(
                        InfoRow(
                            title = "خطوط وصفحات المصحف (KFGQPC V2)",
                            body = "أُتيحت من مجمع الملك فهد لطباعة المصحف الشريف للاستخدام الشخصي والتجاري المجاني، وجميع الحقوق تبقى للمجمع.",
                        ),
                        InfoRow(
                            title = "بيانات التخطيط والفهارس (QUL)",
                            body = "Quranic Universal Library — Tarteel، رخصة المشاع الإبداعي CC BY 4.0.",
                        ),
                        InfoRow(
                            title = "خط عناوين السور (Quran.com)",
                            body = "ملف sura_names من مشروع Quran.com مفتوح المصدر، رخصة MIT.",
                        ),
                        InfoRow(
                            title = "خط الواجهة IBM Plex Sans Arabic",
                            body = "رخصة SIL Open Font License 1.1.",
                        ),
                        InfoRow(
                            title = "خطا Amiri وAmiri Quran",
                            body = "رخصة SIL Open Font License 1.1.",
                        ),
                    ),
                )
            }
            item(key = "privacy") {
                InfoCard(
                    title = "الخصوصية والعمل دون إنترنت",
                    icon = Icons.Rounded.Shield,
                    rows = listOf(
                        InfoRow(
                            title = "القراءة دون إنترنت، وبلا حسابات",
                            body = "لا حسابات ولا جمع لبيانات. جميع الصفحات والفهارس وآخر موضع قراءة والعلامات محفوظة على جهازك، والإنترنت يُستخدم فقط للتحقق من صدور تحديث جديد على GitHub إذا اخترت ذلك أو مرة يوميًا.",
                        ),
                        InfoRow(
                            title = "بلا إعلانات أو مشتتات",
                            body = "لا إعلانات، ولا نوافذ منبثقة، ولا أصوات تلقائية. التطبيق Light Mode فقط لراحة العين أثناء القراءة.",
                        ),
                    ),
                )
            }
            item(key = "footer") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GoldRule(width = 26.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "صُمّم ليكون رفيقك في قيام الليل",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    updateRelease?.let { release ->
        UpdateAvailableDialog(release = release, onDismiss = { updateRelease = null })
    }
}

private data class InfoRow(val title: String, val body: String)

@Composable
private fun InfoCard(title: String, icon: ImageVector, rows: List<InfoRow>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(24.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(Sage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = Forest, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
        }
        Spacer(Modifier.height(12.dp))
        rows.forEachIndexed { index, row ->
            if (index > 0) Spacer(Modifier.height(12.dp))
            Text(row.title, style = MaterialTheme.typography.titleSmall, color = Forest)
            Spacer(Modifier.height(3.dp))
            Text(row.body, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
    }
}
