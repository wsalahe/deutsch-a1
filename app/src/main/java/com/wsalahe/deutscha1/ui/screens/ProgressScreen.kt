package com.wsalahe.deutscha1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun ProgressScreen(repo: ContentRepo, store: ProgressStore, onBack: () -> Unit) {
    val colors = LocalAppColors.current
    val days = store.lastDays(84)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("السلسلة الحالية", store.currentStreak().toString() + " يوم", colors.good, Modifier.weight(1f))
                StatCard("أطول سلسلة", store.longestStreak().toString() + " يوم", colors.der, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("الالتزام", store.compliance().toString() + "%", colors.prep, Modifier.weight(1f))
                StatCard("كلمات اتعلمتها", store.learned.size.toString(), colors.das, Modifier.weight(1f))
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "آخر ١٢ أسبوع", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Muted(text = "كل مربع يوم، وآخر مربع هو النهاردة. الملوّن يعني إنك اشتغلت فيه.")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (week in days.chunked(7)) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (active in week) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (active) colors.good else colors.cardAlt)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "الذاكرة والتوقّع", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Muted(text = "التطبيق بيحسب اللي بتنساه ويرجّعه لك في الميعاد.")
                Spacer(Modifier.height(10.dp))
                val due = store.dueCount()
                val news = repo.words.count { store.isNew(it.id) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("مستحق النهاردة", due.toString(), colors.die, Modifier.weight(1f))
                    StatCard("لسه جديدة", news.toString(), colors.muted, Modifier.weight(1f))
                }
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.card)
                    .padding(14.dp)
            ) {
                Text(text = "المحتوى", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Muted(text = "كلمات: " + repo.words.size + " • أفعال: " + repo.verbs.size + " • جمل: " + repo.sentences.size + " • عبارات: " + repo.phrases.size)
                Spacer(Modifier.height(4.dp))
                Muted(text = "أفضل نتيجة في قسم من الاختبار: " + store.examBest + " من 100 (النجاح 60)")
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(2.dp))
        Muted(text = label, size = 11)
    }
}
