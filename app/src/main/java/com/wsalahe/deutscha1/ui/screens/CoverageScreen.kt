package com.wsalahe.deutscha1.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.audio.AudioPlayer
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.ProgressBar
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun CoverageScreen(repo: ContentRepo, store: ProgressStore, audio: AudioPlayer) {
    val colors = LocalAppColors.current
    val clips = remember { audio.availableClips() }

    val wordClips = repo.words.size * 2
    val verbClips = repo.verbs.size * 10
    val phraseClips = repo.phrases.size
    val sentenceClips = repo.sentences.size
    val readingClips = repo.reading.sumOf { 1 + it.examples.size }
    val courseClips = repo.course.sumOf { 1 + it.examples.size + it.dialogue.size }
    val totalClips = wordClips + verbClips + phraseClips + sentenceClips + readingClips + courseClips
    val voiced = clips.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(text = "التغطية", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted(text = "أرقام حقيقية من المحتوى اللي جوه التطبيق دلوقتي، مش وعود")
            }
        }
        item {
            val lessonsDone = repo.course.size >= 28
            val wordsDone = repo.words.size >= 690
            val audioDone = voiced >= totalClips
            val missing = ArrayList<String>()
            if (!lessonsDone) missing.add("دروس ناقصة")
            if (!wordsDone) missing.add("كلمات ناقصة")
            if (!audioDone) missing.add("تسجيلات صوت ناقصة")
            missing.add("الامتحان التجريبي لسه عيّنة مش امتحان كامل")
            val complete = lessonsDone && wordsDone && audioDone
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background((if (complete) colors.good else colors.die).copy(alpha = 0.10f))
                    .padding(14.dp)
            ) {
                Text(
                    text = if (complete) "المنهج مكتمل، والامتحان لسه عيّنة" else "A1 لسه مش مكتمل",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (complete) colors.good else colors.die
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "الناقص دلوقتي: " + missing.joinToString("، ") + ". التطبيق بيقولك ده بدل ما يعلّم على حاجة خلصت.",
                    fontSize = 13.sp
                )
            }
        }
        item { CoverageRow("كلمات من قايمة جوته", repo.words.size.toString(), "698", colors.das) }
        item { CoverageRow("أفعال بتصريفات كاملة", repo.verbs.size.toString(), "151", colors.prep) }
        item { CoverageRow("عبارات ومحادثات قصيرة", repo.phrases.size.toString(), "18", colors.der) }
        item { CoverageRow("جمل استماع", repo.sentences.size.toString(), "150", colors.der) }
        item { CoverageRow("دروس مشروحة", repo.course.size.toString(), "28", colors.die) }
        item { CoverageRow("حروف وقواعد نطق", repo.reading.size.toString(), "45", colors.good) }
        item { CoverageRow("ملفات صوت في التطبيق", voiced.toString(), totalClips.toString(), colors.der) }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "الصوت", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                ProgressBar(value = if (totalClips == 0) 0f else voiced.toFloat() / totalClips)
                Spacer(Modifier.height(6.dp))
                Muted(text = "أي عنصر لسه من غير تسجيل بيتنطق بصوت التليفون الألماني مؤقتاً.")
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "اللي اتعلمته", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Muted(text = "كلمات: " + store.learned.size + " من " + repo.words.size +
                    " • أيام خلصتها: " + store.completedDays.size + " من 28")
            }
        }
    }
}

@Composable
private fun CoverageRow(label: String, value: String, target: String, color: androidx.compose.ui.graphics.Color) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(text = value + " / " + target, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
