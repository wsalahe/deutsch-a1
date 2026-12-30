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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.CourseLesson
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
    val due = store.dueCount()
    val done = store.isDayComplete(day)
    val streak = store.currentStreak()
    val lesson: CourseLesson? = repo.course.firstOrNull { it.day == day } ?: repo.course.firstOrNull()
    val wordOfDay: Word? = repo.words.getOrNull((day * 3) % (if (repo.words.isEmpty()) 1 else repo.words.size))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(text = "أهلاً يا وليد", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Muted(text = "يومك " + day + " من 28 في خطة A1")
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(colors.der.copy(alpha = 0.28f), colors.card)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Tag(text = "درس النهاردة", color = colors.der)
                        Spacer(Modifier.weight(1f))
                        if (done) Tag(text = "خلصت ✓", color = colors.good)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = lesson?.title ?: "ابدأ من أول درس",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Muted(text = lesson?.subtitle ?: "الدروس بتفتح على الشرح والقواعد والمحادثة")
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.der)
                            .clickable { onLesson() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "افتح الدرس",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    if (due > 0) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.cardAlt)
                                .clickable { onReview() }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "راجع " + due + " كلمة مستحقة", fontSize = 13.sp)
                        }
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
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = streak.toString() + " يوم متواصل", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Muted(text = "الالتزام " + store.compliance() + "% • أطول سلسلة " + store.longestStreak())
                }
                ActivityDots(days = store.lastDays(10))
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .clickable {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(VIDEO_FOLDER)))
                        } catch (e: Exception) {
                        }
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "فيديو الدرس", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Muted(text = "مجلد الكورس على درايف")
                }
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = colors.cardAlt,
                    modifier = Modifier.size(18.dp)
                )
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
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ArticleChip(wordOfDay.article)
                        Spacer(Modifier.size(8.dp))
                        LtrText(text = wordOfDay.word, size = 22, weight = FontWeight.Bold)
                        Spacer(Modifier.size(8.dp))
                        AudioButton(onClick = { play(wordOfDay.audioId, wordOfDay.full, false) })
                        SlowButton(onClick = { play(wordOfDay.audioId, wordOfDay.full, true) })
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(text = wordOfDay.ar, fontSize = 15.sp)
                    Muted(text = wordOfDay.pron)
                    Spacer(Modifier.height(10.dp))
                    LtrText(text = wordOfDay.exDe, size = 13, color = colors.muted)
                }
            }
        }
    }
}
