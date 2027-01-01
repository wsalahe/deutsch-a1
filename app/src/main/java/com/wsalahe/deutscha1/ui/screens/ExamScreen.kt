package com.wsalahe.deutscha1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ExamQuestion
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.data.WritingTask
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.ProgressBar
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

private val sections = listOf("قراءة", "سماع", "كتابة", "كلام")

@Composable
fun ExamScreen(repo: ContentRepo, store: ProgressStore, play: (String, String, Boolean) -> Unit) {
    var mode by remember { mutableStateOf(0) }
    if (mode == 0) {
        ExamChooser(onPractice = { mode = 1 }, onMock = { mode = 2 })
        return
    }
    if (mode == 2) {
        MockExamScreen(repo = repo, store = store, play = play, onExit = { mode = 0 })
        return
    }
    PracticeExam(repo = repo, store = store, play = play)
}

@Composable
private fun ExamChooser(onPractice: () -> Unit, onMock: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "امتحان المستوى", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Muted(text = "زي جوته: أربع أقسام، كل قسم 25، والمجموع 100. النجاح 60 من 100 مع إنك تعمل الأربع أقسام.")
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.der.copy(alpha = 0.14f))
                .clickable(onClick = onMock)
                .padding(16.dp)
        ) {
            Text(text = "امتحان بالوقت", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.der)
            Spacer(Modifier.height(6.dp))
            Text(text = "الأقسام بالترتيب ووقت لكل قسم: قراءة 25 دقيقة، سماع 20، كتابة 20، كلام 15.", fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(text = "كل جملة سماع تتسمع مرتين وبس. مش هينفع توقف ولا ترجع.", fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Muted(text = "ده اللي هيحصل في الامتحان الحقيقي، فجرّبه قبل يوم الامتحان.", size = 11)
        }
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.card)
                .clickable(onClick = onPractice)
                .padding(16.dp)
        ) {
            Text(text = "تدريب", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(text = "من غير وقت. تختار القسم اللي عايزه، تسمع براحتك وتعيد كتير، وتشوف النتيجة بعد كل قسم.", fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Muted(text = "للتعلم والمراجعة، مش محاكاة للامتحان.", size = 11)
        }
    }
}

@Composable
private fun PracticeExam(repo: ContentRepo, store: ProgressStore, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    var section by remember { mutableStateOf(0) }
    var showSummary by remember { mutableStateOf(false) }

    if (showSummary) {
        ExamSummary(store = store, onBack = { showSummary = false })
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in sections.indices) {
                val selected = section == i
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) colors.der.copy(alpha = 0.18f) else colors.cardAlt)
                        .clickable { section = i }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = sections[i],
                        fontSize = 12.sp,
                        color = if (selected) colors.der else colors.muted,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Muted(text = "زي جوته: كل قسم 25 درجة، والمجموع 100", size = 11)
                Muted(text = "النجاح 60 من 100، ولازم تعمل الأربع أقسام", size = 11)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.cardAlt)
                    .clickable { showSummary = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = "الامتحان كامل", fontSize = 11.sp, color = colors.der, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        when (section) {
            0 -> QuizSection("قراءة", repo.exam.reading, play, store, reading = true, sectionIndex = 0, onShowSummary = { showSummary = true })
            1 -> QuizSection("سماع", repo.exam.listening, play, store, reading = false, sectionIndex = 1, onShowSummary = { showSummary = true })
            2 -> WritingSection(repo, play, store)
            else -> SpeakingSection(repo, play)
        }
        }
    }
}

@Composable
private fun QuizSection(
    title: String,
    questions: List<ExamQuestion>,
    play: (String, String, Boolean) -> Unit,
    store: ProgressStore,
    reading: Boolean,
    sectionIndex: Int,
    onShowSummary: () -> Unit
) {
    val colors = LocalAppColors.current
    var index by remember { mutableStateOf(0) }
    var chosen by remember { mutableStateOf(-1) }
    var correct by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(text = "القسم ده لسه بيتجهز", fontSize = 16.sp)
        }
        return
    }

    if (finished) {
        val points = correct * 25 / questions.size
        val passed = points >= 15
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title + ": " + correct + " من " + questions.size, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Muted(text = points.toString() + " من 25 في القسم ده")
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (passed) "قسم كويس" else "تحت النص، محتاج شغل",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (passed) colors.good else colors.die
            )
            Spacer(Modifier.height(4.dp))
            Muted(text = "القاعدة: المجموع 60 من 100، مفيش حد أدنى لكل قسم لوحده")
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.der)
                    .clickable {
                        index = 0
                        chosen = -1
                        correct = 0
                        finished = false
                    }
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(text = "أعد القسم", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardAlt)
                    .clickable(onClick = onShowSummary)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(text = "شوف الامتحان كامل", fontSize = 13.sp)
            }
        }
        return
    }

    val q = questions[index]
    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Muted(text = "سؤال " + (index + 1) + " من " + questions.size)
                Spacer(Modifier.weight(1f))
                Tag(text = title, color = colors.der)
            }
            if (q.partTitle.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = q.partTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.prep
                )
            }
        }
        if (reading && q.text.isNotEmpty()) {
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
        if (!reading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.card)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AudioButton(onClick = { play(q.audio, q.text, false) })
                    Text(text = "اسمع الجملة", fontSize = 14.sp)
                    Spacer(Modifier.weight(1f))
                    Muted(text = "تسمعها مرة واحدة في الامتحان")
                }
            }
        }
        item {
            LtrText(text = q.q, size = 17, weight = FontWeight.SemiBold, maxLines = 6)
        }
        items(q.options.size) { i ->
            val option = q.options[i]
            val isChosen = chosen == i
            val isRight = i == q.answer
            val bg = when {
                chosen == -1 -> colors.card
                isRight -> colors.good.copy(alpha = 0.18f)
                isChosen -> colors.die.copy(alpha = 0.18f)
                else -> colors.card
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg)
                    .clickable {
                        if (chosen == -1) {
                            chosen = i
                            if (i == q.answer) correct++
                        }
                    }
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
                            if (index + 1 >= questions.size) {
                                finished = true
                                store.recordSection(sectionIndex, correct * 25 / questions.size)
                            } else {
                                index++
                                chosen = -1
                            }
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (index + 1 >= questions.size) "شوف النتيجة" else "السؤال اللي بعده",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun WritingSection(repo: ContentRepo, play: (String, String, Boolean) -> Unit, store: ProgressStore) {
    val colors = LocalAppColors.current
    var openIndex by remember { mutableStateOf(-1) }
    var taskRatios by remember { mutableStateOf(mapOf<Int, Int>()) }
    var answer by remember { mutableStateOf("") }
    var formAnswers by remember { mutableStateOf(listOf<String>()) }
    var checked by remember { mutableStateOf(false) }
    var showModel by remember { mutableStateOf(false) }

    if (openIndex == -1) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(text = "الكتابة", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Muted(text = "زي الامتحان: مهمتين بس — استمارة تسجيل ورسالة قصيرة")
                    Muted(text = "اكتب على الموبايل، والتطبيق يقولك العناصر الناقصة، وبعدين يوريك نموذج إجابة")
                }
            }
            items(repo.exam.writing.size) { i ->
                val task = repo.exam.writing[i]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.card)
                        .clickable {
                            openIndex = i
                            answer = ""
                            formAnswers = List(repo.exam.writing[i].fields.size) { "" }
                            checked = false
                            showModel = false
                        }
                        .padding(14.dp)
                ) {
                    if (task.partTitle.isNotEmpty()) {
                        Text(text = task.partTitle, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.prep)
                        Spacer(Modifier.height(2.dp))
                    }
                    Text(text = writingOrdinal(i), fontSize = 12.sp, color = colors.der)
                    Spacer(Modifier.height(4.dp))
                    LtrText(text = task.task, size = 14, maxLines = 6)
                }
            }
        }
        return
    }

    val task = repo.exam.writing[openIndex]
    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (task.partTitle.isNotEmpty()) {
                Text(text = task.partTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.prep)
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.cardAlt)
                    .clickable { openIndex = -1 }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(text = "رجوع", fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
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
                    onValueChange = { v ->
                        formAnswers = formAnswers.toMutableList().also { it[fi] = v }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                if (checked) {
                    val ok = field.keywords.all { formAnswers.getOrElse(fi) { "" }.contains(it, ignoreCase = true) }
                    Text(
                        text = if (ok) "✓ صح" else "✗ الصح: " + field.answer,
                        fontSize = 12.sp,
                        color = if (ok) colors.good else colors.die
                    )
                }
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
        Spacer(Modifier.height(12.dp))
        if (checked && task.fields.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "العناصر المطلوبة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                for (element in task.elements) {
                    val present = element.keywords.any { answer.contains(it, ignoreCase = true) }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (present) "✓" else "✗",
                            color = if (present) colors.good else colors.die,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(0.dp))
                        Text(
                            text = "  " + element.label + if (present) " — موجود" else " — ناقص",
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Muted(text = "التصحيح ده بيدور على العناصر المطلوبة، مش تصحيح نحوي كامل. راجع النموذج تحت.")
            }
        }
        if (showModel) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.good.copy(alpha = 0.10f))
                    .padding(14.dp)
            ) {
                Text(text = "نموذج", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.good)
                Spacer(Modifier.height(6.dp))
                LtrText(text = task.model, size = 14, maxLines = 20)
            }
        }
    }
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(colors.card.copy(alpha = 0.97f))
            .padding(16.dp)
    ) {
        if (checked) {
            Muted(text = "نقطتك في القسم: " + writingPoints(taskRatios) + " من 25 (من المهام اللي عملتها)")
            Spacer(Modifier.height(8.dp))
        }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.der)
                        .clickable {
                            checked = true
                            taskRatios = taskRatios + (openIndex to writingRatio(task, formAnswers, answer))
                            store.recordSection(2, writingPoints(taskRatios))
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "صحح", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.cardAlt)
                        .clickable { showModel = true }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "نموذج الإجابة", fontSize = 13.sp)
                }
            }
    }
    }
}

@Composable
private fun SpeakingSection(repo: ContentRepo, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(text = "الكلام", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Muted(text = "اتكلم بصوت عالي، وبعدين اسمع النموذج وقارن")
            }
        }
        items(repo.exam.speaking.size) { i ->
            val item = repo.exam.speaking[i]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                val prev = if (i > 0) repo.exam.speaking[i - 1].partTitle else ""
                if (item.partTitle.isNotEmpty() && item.partTitle != prev) {
                    Text(
                        text = item.partTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.prep
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(text = item.prompt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioButton(onClick = { play(item.audio, item.model, false) })
                    Spacer(Modifier.height(0.dp))
                    Text(text = "اسمع النموذج", fontSize = 12.sp, color = colors.muted)
                }
                Spacer(Modifier.height(4.dp))
                LtrText(text = item.model, size = 13, color = colors.muted, maxLines = 6)
            }
        }
    }
}

internal fun writingRatio(task: WritingTask, formAnswers: List<String>, answer: String): Int {
    val correct: Int
    val total: Int
    if (task.fields.isNotEmpty()) {
        total = task.fields.size
        correct = task.fields.withIndex().count { (i, f) ->
            f.keywords.all { formAnswers.getOrElse(i) { "" }.contains(it, ignoreCase = true) }
        }
    } else {
        total = task.elements.size
        correct = task.elements.count { e -> e.keywords.any { answer.contains(it, ignoreCase = true) } }
    }
    return if (total == 0) 0 else correct * 100 / total
}

private fun writingOrdinal(index: Int): String = when (index) {
    0 -> "المهمة الأولى"
    1 -> "المهمة التانية"
    2 -> "المهمة التالتة"
    else -> "المهمة " + (index + 1)
}

internal fun writingPoints(ratios: Map<Int, Int>): Int {
    if (ratios.isEmpty()) return 0
    val avg = ratios.values.sum() / ratios.size
    return avg * 25 / 100
}

private val summarySections = listOf("قراءة", "سماع", "كتابة")

@Composable
private fun ExamSummary(store: ProgressStore, onBack: () -> Unit) {
    val colors = LocalAppColors.current
    val scores = (0..2).map { store.examSections[it] ?: -1 }
    val speaking = store.examSpeaking
    val taken = scores.count { it >= 0 } + if (speaking >= 0) 1 else 0
    val total = scores.filter { it >= 0 }.sum() + if (speaking >= 0) speaking else 0
    val passed = taken == 4 && total >= 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "الامتحان كامل", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.cardAlt)
                    .clickable(onClick = onBack)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "رجوع", fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(6.dp))
        Muted(text = "زي جوته: أربع أقسام، كل قسم 25، والمجموع 100. النجاح 60 من 100 مع إنك تعمل الأربع أقسام.")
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
            val msg = when {
                taken < 4 -> "لسه فاضل " + (4 - taken) + " أقسام. المطلوب 60 من 100."
                passed -> "عدّيت: " + total + " من 100."
                else -> "ناقصك " + (60 - total) + " درجة عشان تعدّي."
            }
            Text(
                text = msg,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = when {
                    taken < 4 -> colors.muted
                    passed -> colors.good
                    else -> colors.die
                }
            )
            Spacer(Modifier.height(6.dp))
            Muted(text = "لو قسم جاب قليل، قسم تاني بيغطيه: المهم المجموع 60.", size = 11)
        }

        Spacer(Modifier.height(12.dp))
        for (i in summarySections.indices) {
            SummaryRow(name = summarySections[i], pts = scores[i])
            Spacer(Modifier.height(8.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card)
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "كلام", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (speaking >= 0) speaking.toString() + " من 25" else "لسه",
                    fontSize = 13.sp,
                    color = colors.muted
                )
            }
            Spacer(Modifier.height(6.dp))
            Muted(text = "الكلام مش بيتصحح تلقائي. اسمع النموذج وقيّم نفسك:", size = 11)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (v in listOf(0, 5, 10, 15, 20, 25)) {
                    val sel = speaking == v
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) colors.der.copy(alpha = 0.18f) else colors.cardAlt)
                            .clickable { store.setSpeakingSelf(v) }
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

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SummaryRow(name: String, pts: Int) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text(
            text = if (pts >= 0) pts.toString() + " من 25" else "لسه",
            fontSize = 13.sp,
            color = colors.muted
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = when {
                pts < 0 -> "لسه"
                pts >= 15 -> "تمام"
                else -> "محتاج شغل"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = when {
                pts < 0 -> colors.muted
                pts >= 15 -> colors.good
                else -> colors.die
            }
        )
    }
}
