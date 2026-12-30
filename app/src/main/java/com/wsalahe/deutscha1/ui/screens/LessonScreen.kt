package com.wsalahe.deutscha1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.CourseLesson
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.Divider
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.SlowButton
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun LessonScreen(
    repo: ContentRepo,
    store: ProgressStore,
    play: (String, String, Boolean) -> Unit,
    lessonId: String,
    onStartPractice: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val lesson: CourseLesson? = repo.courseLesson(lessonId)

    if (lesson == null) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(text = "الدرس لسه بيتجهز", fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Muted(text = "المحتوى بينزل على دفعات.")
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp)
    ) {
        Text(text = "اليوم " + lesson.day, fontSize = 12.sp, color = colors.der)
        Spacer(Modifier.height(4.dp))
        Text(text = lesson.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Muted(text = lesson.subtitle)

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.card)
                .padding(16.dp)
        ) {
            Text(text = "الشرح", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(text = lesson.explain, fontSize = 15.sp, lineHeight = 26.sp)
            if (lesson.note.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.prep.copy(alpha = 0.12f))
                        .padding(12.dp)
                ) {
                    Text(text = lesson.note, fontSize = 13.sp, color = colors.prep)
                }
            }
        }

        if (lesson.grammar.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(16.dp)
            ) {
                Text(text = "القواعد", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                for (row in lesson.grammar) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.width(110.dp)) {
                            LtrText(text = row.item, size = 14, weight = FontWeight.SemiBold, color = colors.der)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = row.meaning, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            if (row.note.isNotEmpty()) {
                                Muted(text = row.note, size = 11)
                            }
                        }
                    }
                    Divider()
                }
            }
        }

        if (lesson.examples.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(16.dp)
            ) {
                Text(text = "أمثلة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                for (ex in lesson.examples) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AudioButton(onClick = { play(ex.audio, ex.de, false) }, size = 32)
                        Column(modifier = Modifier.weight(1f)) {
                            LtrText(text = ex.de, size = 15, weight = FontWeight.Medium)
                            Text(text = ex.ar, fontSize = 13.sp, color = colors.muted)
                        }
                        Muted(text = ex.pron, size = 11)
                    }
                }
            }
        }

        if (lesson.dialogue.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(16.dp)
            ) {
                Text(text = "محادثة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Muted(text = "اضغط على أي سطر تسمعه، واللون بيفرّق بين المتكلمين")
                Spacer(Modifier.height(10.dp))
                for (line in lesson.dialogue) {
                    val tint = if (line.gender == "f") colors.die else colors.der
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tint.copy(alpha = 0.10f))
                            .clickable { play(line.audio, line.de, false) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = line.speaker, fontSize = 11.sp, color = tint, fontWeight = FontWeight.Bold)
                            LtrText(text = line.de, size = 14, weight = FontWeight.Medium)
                            Text(text = line.ar, fontSize = 12.sp, color = colors.muted)
                            Muted(text = line.pron, size = 10)
                        }
                        AudioButton(onClick = { play(line.audio, line.de, false) }, size = 30)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.der)
                .clickable { onStartPractice(lesson.id) }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "ابدأ التمارين على كلمات الدرس", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(24.dp))
    }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.card)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AudioButton(onClick = { play(lesson.explainAudio, lesson.explain, false) })
            Spacer(Modifier.size(2.dp))
            Text(
                text = "اسمع الشرح",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.der
            )
            Spacer(Modifier.weight(1f))
            SlowButton(onClick = { play(lesson.explainAudio, lesson.explain, true) })
        }
    }
}
