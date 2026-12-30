package com.wsalahe.deutscha1.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.Lesson
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.ProgressBar
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun LessonsScreen(repo: ContentRepo, store: ProgressStore, onOpen: (String) -> Unit) {
    val colors = LocalAppColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val count = if (repo.course.isNotEmpty()) repo.course.size else repo.lessons.size
            Muted(text = count.toString() + " درس A1، بكلمات وجرامر ومثال وصوت لكل كلمة")
        }
        if (repo.course.isNotEmpty()) {
            items(repo.course, key = { it.id }) { lesson ->
                CourseRow(lesson, onOpen)
            }
        } else {
            items(repo.lessons) { lesson ->
                LessonRow(lesson, repo, store, onOpen)
            }
        }
    }
}

@Composable
private fun CourseRow(lesson: com.wsalahe.deutscha1.data.CourseLesson, onOpen: (String) -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .clickable { onOpen(lesson.id) }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.der.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = lesson.day.toString(), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.der)
            }
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = lesson.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Muted(text = lesson.subtitle, size = 11)
            }
            Spacer(Modifier.size(8.dp))
            Tag(text = lesson.words.size.toString() + " كلمة", color = colors.das)
        }
    }
}

@Composable
private fun LessonRow(lesson: Lesson, repo: ContentRepo, store: ProgressStore, onOpen: (String) -> Unit) {
    val colors = LocalAppColors.current
    val words = repo.wordsOfLesson(lesson.id)
    val learned = words.count { store.learned.contains(it.id) }
    val progress = if (words.isEmpty()) 0f else learned.toFloat() / words.size
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .clickable { onOpen(lesson.id) }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.der.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = lesson.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.der)
            }
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = lesson.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Muted(text = lesson.subtitle, size = 11)
            }
            Spacer(Modifier.size(8.dp))
            Tag(text = words.size.toString() + " كلمة", color = colors.das)
        }
        if (lesson.grammar.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(text = lesson.grammar, fontSize = 12.sp, color = colors.muted)
        }
        Spacer(Modifier.height(10.dp))
        ProgressBar(value = progress)
    }
}
