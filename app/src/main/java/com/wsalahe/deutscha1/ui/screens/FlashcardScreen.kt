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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.data.Word
import com.wsalahe.deutscha1.ui.components.ArticleChip
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.Divider
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.ProgressBar
import com.wsalahe.deutscha1.ui.components.SlowButton
import com.wsalahe.deutscha1.ui.components.StarButton
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors
import com.wsalahe.deutscha1.ui.theme.articleColor

@Composable
fun FlashcardScreen(
    repo: ContentRepo,
    store: ProgressStore,
    play: (String, String, Boolean) -> Unit,
    lessonId: String?,
    onDone: () -> Unit
) {
    val colors = LocalAppColors.current
    val deck = remember(lessonId) {
        if (lessonId == null) {
            val due = store.dueIds()
            val dueWords = repo.words.filter { due.contains(it.id) }
            if (dueWords.isEmpty()) repo.words.take(20) else dueWords
        } else {
            val courseLesson = repo.courseLesson(lessonId)
            if (courseLesson != null && courseLesson.words.isNotEmpty()) {
                courseLesson.words.mapNotNull { repo.word(it) }
            } else {
                repo.wordsOfLesson(lessonId)
            }
        }
    }
    var index by remember(lessonId) { mutableStateOf(0) }
    var chosen by remember(lessonId) { mutableStateOf("") }
    var revealed by remember(lessonId) { mutableStateOf(false) }

    if (deck.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(text = "مفيش بطاقات في الدرس ده لسه", fontSize = 16.sp)
            Spacer(Modifier.height(8.dp))
            Muted(text = "الكلمات بتتضاف مع تحديث المحتوى الجاي.")
        }
        return
    }

    if (index >= deck.size) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "خلصت المجموعة 🎉", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Muted(text = "راجع تاني بكرة، التطبيق هيفكرك بالكلمات اللي محتاجة مراجعة.")
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.der)
                    .clickable { onDone() }
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text(text = "تمام", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    val word = deck[index]
    val scroll = rememberScrollState()
    LaunchedEffect(revealed, index) {
        if (revealed) {
            scroll.animateScrollTo(scroll.maxValue)
        } else {
            scroll.scrollTo(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LtrText(text = (index + 1).toString() + " / " + deck.size, size = 12, color = colors.muted, maxLines = 1)
            Spacer(Modifier.size(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                ProgressBar(value = (index + 1).toFloat() / deck.size)
            }
        }
        Spacer(Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.card)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(text = word.category, color = colors.das)
                Spacer(Modifier.size(6.dp))
                Tag(text = word.level, color = colors.der)
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { store.markLearned(word.id) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "اتعلمتها",
                        tint = if (store.learned.contains(word.id)) colors.good else colors.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
                StarButton(on = store.favourites.contains(word.id)) { store.toggleFavourite(word.id) }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LtrText(text = word.word, size = 30, weight = FontWeight.Bold)
                Spacer(Modifier.size(8.dp))
                AudioButton(onClick = { play(word.audioId, word.full, false) }, size = 40)
                SlowButton(onClick = { play(word.audioId, word.full, true) })
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Muted(text = word.pron, size = 14)
                Spacer(Modifier.size(6.dp))
                if (store.learned.contains(word.id)) {
                    Tag(text = "اتعلمتها", color = colors.good)
                }
            }
            Spacer(Modifier.height(16.dp))
            Divider()
            Spacer(Modifier.height(14.dp))
            Text(text = "إيه الأداة الصح؟", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (article in listOf("der", "die", "das")) {
                    val c = articleColor(article, colors)
                    val isChosen = chosen == article
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isChosen) c else c.copy(alpha = 0.12f))
                            .clickable {
                                chosen = article
                                revealed = true
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LtrText(
                            text = article,
                            size = 16,
                            weight = FontWeight.Bold,
                            color = if (isChosen) Color.White else c,
                            maxLines = 1
                        )
                    }
                }
            }
            if (!revealed) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.cardAlt)
                        .clickable { revealed = true }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "اظهر الإجابة", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (revealed) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.card)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ArticleChip(word.article)
                    Spacer(Modifier.size(6.dp))
                    LtrText(text = word.word, size = 20, weight = FontWeight.Bold)
                    Spacer(Modifier.size(6.dp))
                    if (word.plural.isNotEmpty() && word.plural != word.word) {
                        Muted(text = "الجمع: " + word.plural, size = 12)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(text = word.ar, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag(text = word.en, color = colors.der)
                    Spacer(Modifier.size(6.dp))
                    if (word.article.isNotEmpty()) {
                        Tag(text = word.article + " (" + word.genderAr + ")", color = articleColor(word.article, colors))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Muted(text = word.pron, size = 14)
                Spacer(Modifier.height(12.dp))
                Divider()
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioButton(onClick = { play(word.exampleAudioId, word.exDe, false) })
                    SlowButton(onClick = { play(word.exampleAudioId, word.exDe, true) })
                    Spacer(Modifier.size(8.dp))
                    LtrText(text = word.exDe, size = 14, weight = FontWeight.Medium)
                }
                Spacer(Modifier.height(4.dp))
                Text(text = word.exAr, fontSize = 13.sp, color = colors.muted)
                LtrText(text = word.exEn, size = 12, color = colors.muted)
            }

            Spacer(Modifier.height(12.dp))
            Text(text = "قيّم نفسك", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RatingButton("نسيت", "بعد 3 كروت", colors.die, Modifier.weight(1f)) {
                    store.rate(word.id, 0)
                    chosen = ""
                    revealed = false
                    index++
                }
                RatingButton("صعب", "بكرة", colors.prep, Modifier.weight(1f)) {
                    store.rate(word.id, 1)
                    chosen = ""
                    revealed = false
                    index++
                }
                RatingButton("جيد", "بكرة", colors.der, Modifier.weight(1f)) {
                    store.rate(word.id, 2)
                    chosen = ""
                    revealed = false
                    index++
                }
                RatingButton("سهل", "بعد 3 أيام", colors.good, Modifier.weight(1f)) {
                    store.rate(word.id, 3)
                    chosen = ""
                    revealed = false
                    index++
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RatingButton(label: String, hint: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = hint, fontSize = 9.sp, color = color)
    }
}
