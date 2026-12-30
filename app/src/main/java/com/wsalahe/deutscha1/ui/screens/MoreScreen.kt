package com.wsalahe.deutscha1.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.BuildConfig
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

private const val DW_LINK = "https://learngerman.dw.com/en/a1-a2-learning-german-with-audio/a-2121004"
private const val FORVO_LINK = "https://forvo.com/languages/de/"
private const val GOETHE_LINK = "https://www.goethe.de/pro/relaunch/prf/en/Goethe-Zertifikat_A1_Wortliste.pdf"

@Composable
fun MoreScreen(
    repo: ContentRepo,
    store: ProgressStore,
    onProgress: () -> Unit,
    onReview: () -> Unit,
    onReading: () -> Unit,
    onCoverage: () -> Unit,
    onExam: () -> Unit
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current

    fun open(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Tile("تقدمي", "السلسلة والالتزام والخريطة اليومية", colors.der, { onProgress() })
        }
        item {
            Tile("مراجعة سريعة", "بطاقات الكلمات المستحقة النهاردة", colors.das, { onReview() })
        }
        item {
            Tile("إزاي تقرا أي كلمة", "الحروف وقواعد النطق، وجرّب أي كلمة بنفسك", colors.prep, { onReading() })
        }
        item {
            Tile("امتحان المستوى", "قراءة وسماع وكتابة وكلام، بنتيجة على كل قسم", colors.der, { onExam() })
        }
        item {
            Tile("التغطية: A1 كامل ولا لأ؟", "أرقام حقيقية لكل قسم، من غير تجميل", colors.die, { onCoverage() })
        }
        item {
            Text(text = "مصادر استماع إضافية", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Muted(text = "الصوت بتاع التطبيق هو الأساس ومسجّل بصوت واحد ثابت. دي مصادر خارجية للتوسّع.")
        }
        item {
            Tile("DW — Audiotrainer", "١٠٠ درس صوتي A1 و A2 من دويتشه ڤيله", colors.der, { open(DW_LINK) })
        }
        item {
            Tile("Forvo", "نطق الكلمات بصوت ناطقين ألمان", colors.prep, { open(FORVO_LINK) })
        }
        item {
            Tile("قائمة جوته A1", "قائمة الكلمات الرسمية PDF", colors.das, { open(GOETHE_LINK) })
        }
        item {
            Spacer(Modifier.height(6.dp))
            Muted(text = "المحتوى: " + repo.words.size + " كلمة، " + repo.verbs.size + " فعل، " + repo.sentences.size + " جملة، " + repo.phrases.size + " عبارة")
            Spacer(Modifier.height(2.dp))
            Muted(text = "النسخة " + BuildConfig.VERSION_NAME, size = 11)
        }
    }
}

@Composable
private fun Tile(title: String, subtitle: String, color: androidx.compose.ui.graphics.Color, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.muted,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Muted(text = subtitle, size = 12)
    }
}
