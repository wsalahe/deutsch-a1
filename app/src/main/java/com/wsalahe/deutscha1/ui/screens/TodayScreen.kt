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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.data.Word
import com.wsalahe.deutscha1.ui.components.ActivityDots
import com.wsalahe.deutscha1.ui.components.ArticleChip
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.ProgressBar
import com.wsalahe.deutscha1.ui.components.SlowButton
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

private const val VIDEO_FOLDER = "https://drive.google.com/drive/folders/1r_U312W_Kr9PnCInwVHsd8mGFRcKq7zp"

@Composable
fun TodayScreen(
    repo: ContentRepo,
    store: ProgressStore,
    play: (String, String, Boolean) -> Unit,
    onReview: () -> Unit,
    onLesson: () -> Unit,
    onProgress: () -> Unit
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val day = store.planDayNumber()
    val newWords = repo.wordsForDay(day)
    val due = store.dueCount()
    val sentences = repo.sentencesForDay(day)
    val done = store.isDayComplete(day)
    val streak = store.currentStreak()
    val wordOfDay: Word? = repo.words.getOrNull((day * 3) % (if (repo.words.isEmpty()) 1 else repo.words.size))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(text = "أهلاً يا وليد", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted(text = "يومك في الخطة: " + day + " من 28")
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(colors.der.copy(alpha = 0.22f), colors.card)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "خطة النهاردة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Tag(text = if (done) "خلصت" else "فاضل شغل", color = if (done) colors.good else colors.prep)
                    }
                    Spacer(Modifier.height(10.dp))
                    ProgressBar(value = day / 28f)
                    Spacer(Modifier.height(6.dp))
                    Muted(text = "اليوم " + day + " من 28 يوم")
                    Spacer(Modifier.height(14.dp))
                    StepRow("٢٥ كلمة جديدة", newWords.size.toString() + " جاهزة", newWords.isNotEmpty())
                    StepRow("مراجعة اللي فات", due.toString() + " كلمة مستحقة", due == 0)
                    StepRow("استماع", sentences.size.toString() + " جملة النهاردة", sentences.isNotEmpty())
                    StepRow(
                        "فيديو الدرس",
                        "افتح مجلد الكورس",
                        false,
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(VIDEO_FOLDER)))
                            } catch (e: Exception) {
                            }
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BigButton(
                            text = "افتح درس النهاردة",
                            color = colors.der,
                            modifier = Modifier.weight(1f),
                            onClick = onLesson
                        )
                        BigButton(
                            text = if (due > 0) "مراجعة (" + due + ")" else if (done) "خلصت ✓" else "خلصت النهاردة",
                            color = if (done) colors.good else colors.cardAlt,
                            modifier = Modifier.weight(1f),
                            onClick = { if (due > 0) onReview() else store.completeDay(day) }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .clickable { onProgress() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = streak.toString() + " يوم متواصل", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Muted(text = "أطول سلسلة: " + store.longestStreak() + " يوم • الالتزام: " + store.compliance() + "%")
                }
                ActivityDots(days = store.lastDays(14))
            }
        }

        if (wordOfDay != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.card)
                        .padding(16.dp)
                ) {
                    Muted(text = "كلمة النهاردة")
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArticleChip(wordOfDay.article)
                        Spacer(Modifier.size(8.dp))
                        LtrText(text = wordOfDay.word, size = 22, weight = FontWeight.Bold)
                        Spacer(Modifier.size(8.dp))
                        AudioButton(onClick = { play(wordOfDay.audioId, wordOfDay.full, false) })
                        SlowButton(onClick = { play(wordOfDay.audioId, wordOfDay.full, true) })
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = wordOfDay.ar, fontSize = 15.sp)
                    Muted(text = wordOfDay.pron)
                    Spacer(Modifier.height(8.dp))
                    LtrText(text = wordOfDay.exDe, size = 13, color = colors.muted)
                    Text(text = wordOfDay.exAr, fontSize = 12.sp, color = colors.muted)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallTile("الدروس", "١٤ درس", colors.das, Modifier.weight(1f), onLesson)
                SmallTile("تقدمي", store.learned.size.toString() + " كلمة", colors.der, Modifier.weight(1f), onProgress)
            }
        }
    }
}

@Composable
private fun StepRow(title: String, subtitle: String, complete: Boolean, onClick: (() -> Unit)? = null) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (complete) colors.good else colors.cardAlt),
            contentAlignment = Alignment.Center
        ) {
            if (complete) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = colors.card, modifier = Modifier.size(14.dp))
            }
        }
        Spacer(Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp)
            Muted(text = subtitle, size = 11)
        }
    }
}

@Composable
private fun BigButton(text: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SmallTile(title: String, subtitle: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
        Spacer(Modifier.height(4.dp))
        Muted(text = subtitle)
    }
}
