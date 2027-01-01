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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.BuildConfig
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ExamQuestion
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.theme.LocalAppColors
import kotlinx.coroutines.delay

private data class MockPart(val index: Int, val name: String, val minutes: Int)

private fun partMinutes(real: Int): Int = if (BuildConfig.SHORT_CLOCK) 2 else real

private val mockParts = listOf(
    MockPart(0, "قراءة", partMinutes(25)),
    MockPart(1, "سماع", partMinutes(20)),
    MockPart(2, "كتابة", partMinutes(20)),
    MockPart(3, "كلام", partMinutes(15))
)

@Composable
fun MockExamScreen(
    repo: ContentRepo,
    store: ProgressStore,
    play: (String, String, Boolean) -> Unit,
    onExit: () -> Unit
) {
    val colors = LocalAppColors.current
    var partIndex by remember { mutableStateOf(0) }
    var remaining by remember { mutableStateOf(mockParts[0].minutes * 60) }
    var scores by remember { mutableStateOf(mapOf<Int, Int>()) }
    var finished by remember { mutableStateOf(false) }
    var exitArmed by remember { mutableStateOf(false) }

    fun advance(points: Int) {
        if (finished) return
        val part = mockParts[partIndex]
        scores = scores + (part.index to points)
        store.recordSection(part.index, points)
        if (partIndex + 1 >= mockParts.size) {
            finished = true
        } else {
            partIndex += 1
            remaining = mockParts[partIndex].minutes * 60
        }
    }

    if (finished) {
        MockResult(scores = scores, onExit = onExit)
        return
    }

    LaunchedEffect(partIndex) {
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        advance(0)
    }

    val part = mockParts[partIndex]
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = part.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Muted(text = "قسم " + (partIndex + 1) + " من " + mockParts.size + " • زي الامتحان، مش هينفع توقف", size = 10)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (remaining < 120) colors.die.copy(alpha = 0.18f) else colors.cardAlt)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = clock(remaining),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (remaining < 120) colors.die else colors.der
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.cardAlt)
                    .clickable { if (exitArmed) onExit() else exitArmed = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = if (exitArmed) "متأكد؟" else "خروج", fontSize = 11.sp, color = colors.muted)
            }
        }
        key(partIndex) {
            when (partIndex) {
                0 -> MockQuiz(repo.exam.reading, null, onDone = { advance(it) })
                1 -> MockQuiz(repo.exam.listening, play, onDone = { advance(it) })
                2 -> MockWriting(repo, onDone = { advance(it) })
                else -> MockSpeaking(repo, play, onDone = { advance(it) })
            }
        }
    }
}

private fun clock(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return m.toString() + ":" + (if (s < 10) "0" + s else s.toString())
}

@Composable
private fun MockQuiz(
    questions: List<ExamQuestion>,
    play: ((String, String, Boolean) -> Unit)?,
    onDone: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    var index by remember { mutableStateOf(0) }
    var chosen by remember { mutableStateOf(-1) }
    var correct by remember { mutableStateOf(0) }
    var plays by remember { mutableStateOf(0) }

    if (questions.isEmpty()) {
        onDone(0)
        return
    }
    val q = questions[index]

    if (play != null) {
        LaunchedEffect(index) {
            plays = 1
            play(q.audio, q.text, false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Muted(text = "سؤال " + (index + 1) + " من " + questions.size)
                    Spacer(Modifier.weight(1f))
                    if (q.partTitle.isNotEmpty()) {
                        Text(text = q.partTitle, fontSize = 11.sp, color = colors.prep)
                    }
                }
            }
            if (play == null && q.text.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.card)
                            .padding(16.dp)
                    ) {
                        LtrText(text = q.text, size = 15)
                    }
                }
            }
            if (play != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.card)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AudioButton(onClick = {
                            if (plays < 2) {
                                plays += 1
                                play(q.audio, q.text, false)
                            }
                        })
                        Text(text = "اسمع الجملة", fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Muted(text = if (plays < 2) "مرة واحدة بس فاضلة" else "خلصت المرتين", size = 10)
                    }
                }
            }
            item {
                LtrText(text = q.q, size = 17, weight = FontWeight.SemiBold, maxLines = 6)
            }
            items(q.options.size) { i ->
                val option = q.options[i]
                val isChosen = chosen == i
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isChosen) colors.der.copy(alpha = 0.18f) else colors.card)
                        .clickable { if (chosen == -1) chosen = i }
                        .padding(14.dp)
                ) {
                    LtrText(text = option, size = 15)
                }
            }
        }
        if (chosen != -1) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(colors.card.copy(alpha = 0.97f))
                    .padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.der)
                        .clickable {
                            val gained = if (chosen == q.answer) 1 else 0
                            val total = correct + gained
                            if (index + 1 >= questions.size) {
                                onDone(total * 25 / questions.size)
                            } else {
                                correct = total
                                index += 1
                                chosen = -1
                                plays = 0
                            }
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (index + 1 >= questions.size) "خلص القسم" else "السؤال اللي بعده",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MockWriting(repo: ContentRepo, onDone: (Int) -> Unit) {
    val colors = LocalAppColors.current
    val tasks = repo.exam.writing
    var taskIdx by remember { mutableStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var formAnswers by remember { mutableStateOf(List(tasks.firstOrNull()?.fields?.size ?: 0) { "" }) }
    var ratios by remember { mutableStateOf(mapOf<Int, Int>()) }

    if (tasks.isEmpty()) {
        onDone(0)
        return
    }
    val task = tasks[taskIdx]

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp)
        ) {
            if (task.partTitle.isNotEmpty()) {
                Text(text = task.partTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.prep)
                Spacer(Modifier.height(4.dp))
            }
            Text(text = task.task, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            if (task.source.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.card)
                        .padding(14.dp)
                ) {
                    LtrText(text = task.source, size = 14, maxLines = 10)
                }
                Spacer(Modifier.height(10.dp))
            }
            if (task.fields.isNotEmpty()) {
                for ((fi, field) in task.fields.withIndex()) {
                    Text(text = field.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = formAnswers.getOrElse(fi) { "" },
                        onValueChange = { v -> formAnswers = formAnswers.toMutableList().also { it[fi] = v } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }
            } else {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    placeholder = { Text("اكتب بالألماني هنا") },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.card.copy(alpha = 0.97f))
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.der)
                    .clickable {
                        val ratio = writingRatio(task, formAnswers, answer)
                        val next = ratios + (taskIdx to ratio)
                        if (taskIdx + 1 >= tasks.size) {
                            onDone(writingPoints(next))
                        } else {
                            ratios = next
                            taskIdx += 1
                            answer = ""
                            formAnswers = List(tasks[taskIdx].fields.size) { "" }
                        }
                    }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (taskIdx + 1 >= tasks.size) "خلص القسم" else "المهمة اللي بعدها",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MockSpeaking(repo: ContentRepo, play: (String, String, Boolean) -> Unit, onDone: (Int) -> Unit) {
    val colors = LocalAppColors.current
    var self by remember { mutableStateOf(-1) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(repo.exam.speaking.size) { i ->
                val item = repo.exam.speaking[i]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.card)
                        .padding(14.dp)
                ) {
                    if (item.partTitle.isNotEmpty()) {
                        Text(text = item.partTitle, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.prep)
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(text = item.prompt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AudioButton(onClick = { play(item.audio, item.model, false) })
                        Text(text = "اسمع النموذج", fontSize = 12.sp, color = colors.muted)
                    }
                    Spacer(Modifier.height(4.dp))
                    LtrText(text = item.model, size = 13, color = colors.muted, maxLines = 6)
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.card)
                        .padding(14.dp)
                ) {
                    Text(text = "قيّم كلامك من 25", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (v in listOf(0, 5, 10, 15, 20, 25)) {
                            val sel = self == v
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) colors.der.copy(alpha = 0.18f) else colors.cardAlt)
                                    .clickable { self = v }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = v.toString(),
                                    fontSize = 12.sp,
                                    color = if (sel) colors.der else colors.muted,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(colors.card.copy(alpha = 0.97f))
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (self >= 0) colors.der else colors.cardAlt)
                    .clickable { if (self >= 0) onDone(self) }
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (self >= 0) "خلص الامتحان" else "قيّم كلامك الأول",
                    color = if (self >= 0) Color.White else colors.muted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MockResult(scores: Map<Int, Int>, onExit: () -> Unit) {
    val colors = LocalAppColors.current
    var total = 0
    for (p in mockParts) total += scores[p.index] ?: 0
    val passed = total >= 60
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)
    ) {
        Text(text = "نتيجة الامتحان بالوقت", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Muted(text = "زي جوته: النجاح 60 من 100، ولازم الأربع أقسام")
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .padding(14.dp)
        ) {
            Text(text = "المجموع: " + total + " من 100", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (passed) "عدّيت: " + total + " من 100." else "ناقصك " + (60 - total) + " درجة عشان تعدّي.",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (passed) colors.good else colors.die
            )
        }
        Spacer(Modifier.height(12.dp))
        for (p in mockParts) {
            val pts = scores[p.index] ?: 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = p.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(text = pts.toString() + " من 25", fontSize = 13.sp, color = colors.muted)
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(colors.cardAlt)
                .clickable(onClick = onExit)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(text = "رجوع", fontSize = 13.sp)
        }
    }
}
