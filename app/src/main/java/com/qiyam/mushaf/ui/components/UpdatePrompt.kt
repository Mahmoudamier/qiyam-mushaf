package com.qiyam.mushaf.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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

/** A calm dialog announcing the newer build published on GitHub, with a download action. */
@Composable
fun UpdateAvailableDialog(release: LatestRelease, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text("يوجد تحديث جديد", style = MaterialTheme.typography.titleLarge, color = Ink)
        },
        text = {
            Text(
                text = "صدر إصدار ${ArabicText.digits(release.version)} من تطبيق قيام على GitHub،" +
                    " وهو أحدث من إصدارك الحالي. نزّله وثبّته فوق الحالي — ستُحفظ قراءتك وعلاماتك كما هي.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                modifier = Modifier.padding(top = 2.dp),
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(release.url))
                    runCatching { context.startActivity(intent) }
                    onDismiss()
                },
            ) {
                Text("تنزيل التحديث", color = Forest, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لاحقًا", color = Muted) }
        },
    )
}
