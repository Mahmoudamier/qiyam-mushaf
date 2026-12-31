package com.qiyam.mushaf.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qiyam.mushaf.ui.theme.Forest
import com.qiyam.mushaf.ui.theme.Ink
import com.qiyam.mushaf.ui.theme.InkSoft
import com.qiyam.mushaf.ui.theme.Muted
import com.qiyam.mushaf.ui.theme.Paper
import com.qiyam.mushaf.util.ArabicText
import com.qiyam.mushaf.util.LatestRelease
import com.qiyam.mushaf.util.UpdateChecker
import kotlinx.coroutines.launch
import java.io.File

/**
 * Hands a downloaded APK to the system installer. The download already happened inside the
 * app; Android shows its mandatory confirmation screen, launched from the foreground dialog
 * so it reliably appears (background launches are blocked on modern Android).
 */
private fun installApk(context: Context, file: File) {
    val uri = androidx.core.content.FileProvider.getUriForFile(
        context, "${context.packageName}.fileprovider", file,
    )
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }
}

/**
 * Announces the newer GitHub build and updates in-app: downloads the APK with progress, then
 * hands it to the system installer. No external browser is involved.
 */
@Composable
fun UpdateAvailableDialog(release: LatestRelease, onDismiss: () -> Unit) {
    val activityContext = LocalContext.current
    val context = activityContext.applicationContext
    val scope = rememberCoroutineScope()
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(-1f) }
    var downloaded by remember { mutableStateOf<File?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    fun startDownload() {
        if (downloading) return
        downloading = true
        error = null
        progress = -1f
        scope.launch {
            try {
                val file = UpdateChecker.downloadApk(context, release) { p -> progress = p }
                downloaded = file
            } catch (e: Exception) {
                error = "تعذّر تنزيل التحديث — تحقق من الاتصال وحاول مرة أخرى."
            } finally {
                downloading = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text("يوجد تحديث جديد", style = MaterialTheme.typography.titleLarge, color = Ink)
        },
        text = {
            Column {
                Text(
                    text = "صدر إصدار ${ArabicText.digits(release.version)} من تطبيق قيام،" +
                        " وهو أحدث من إصدارك الحالي. نزّله وثبّته من داخل التطبيق —" +
                        " ستُحفظ قراءتك وعلاماتك ومنبّهك كما هي.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    modifier = Modifier.padding(top = 2.dp),
                )
                if (downloading) {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(
                        progress = { if (progress >= 0f) progress else 0f },
                        modifier = Modifier.fillMaxWidth(),
                        color = Forest,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (progress >= 0f) {
                            "جارٍ تنزيل التحديث… ${ArabicText.percent(progress)}"
                        } else {
                            "جارٍ تنزيل التحديث…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                } else if (downloaded != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "اكتمل التنزيل، والتحديث جاهز للتثبيت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Forest,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted,
                    )
                }
            }
        },
        confirmButton = {
            when {
                downloaded != null -> TextButton(onClick = {
                    // Launch the installer from the foreground activity, then close the dialog.
                    installApk(activityContext, downloaded!!)
                    onDismiss()
                }) { Text("تثبيت التحديث", color = Forest, fontWeight = FontWeight.Bold) }

                downloading -> TextButton(onClick = onDismiss) { Text("إلغاء التنزيل", color = Muted) }

                error != null -> TextButton(onClick = { startDownload() }) {
                    Text("إعادة المحاولة", color = Forest, fontWeight = FontWeight.Bold)
                }

                release.apkUrl.isNotBlank() -> TextButton(onClick = { startDownload() }) {
                    Text("تنزيل التحديث داخل التطبيق", color = Forest, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (downloaded == null) {
                TextButton(onClick = onDismiss) { Text("لاحقًا", color = Muted) }
            }
        },
    )
}
