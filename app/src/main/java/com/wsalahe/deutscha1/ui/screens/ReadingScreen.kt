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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.data.ContentRepo
import com.wsalahe.deutscha1.data.ReadingItem
import com.wsalahe.deutscha1.data.Translit
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun ReadingScreen(repo: ContentRepo, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    var typed by remember { mutableStateOf("") }
    val letters = repo.reading.filter { it.kind == "letter" }
    val rules = repo.reading.filter { it.kind == "rule" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(text = "إزاي تقرا أي كلمة", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted(text = "الحروف وأصواتها، والقواعد اللي بتحدد النطق، وجرّب أي كلمة بنفسك")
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
                Text(text = "اكتب أي كلمة ألماني وشوف نطقها", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("مثال: Entschuldigung") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                if (typed.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LtrText(text = typed, size = 16, weight = FontWeight.SemiBold)
                        Spacer(Modifier.size(8.dp))
                        AudioButton(onClick = { play("typed_none", typed, false) })
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Translit.text(typed),
                        fontSize = 18.sp,
                        color = colors.der,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Text(text = "الحروف", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        items(letters, key = { it.id }) { item ->
            LetterRow(item, play)
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(text = "قواعد القراءة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Muted(text = "القواعد دي هي اللي بتحدد إزاي الكلمة بتتنطق")
        }
        items(rules, key = { it.id }) { item ->
            RuleCard(item, play)
        }
    }
}

@Composable
private fun LetterRow(item: ReadingItem, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    val ex = item.examples.firstOrNull()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.der.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            LtrText(text = item.title, size = 20, weight = FontWeight.Bold, color = colors.der, maxLines = 1)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "صوته: " + item.sound, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.size(6.dp))
                if (ex != null) {
                    Tag(text = ex.de, color = colors.das)
                }
            }
            Muted(text = item.note, size = 11)
        }
        if (ex != null) {
            AudioButton(onClick = { play(ex.audio, ex.de, false) })
        }
    }
}

@Composable
private fun RuleCard(item: ReadingItem, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LtrText(text = item.title, size = 17, weight = FontWeight.Bold, color = colors.prep, maxLines = 1)
            Spacer(Modifier.size(8.dp))
            Tag(text = "بينطق " + item.sound, color = colors.der)
        }
        Spacer(Modifier.height(6.dp))
        Text(text = item.note, fontSize = 13.sp, color = colors.muted)
        Spacer(Modifier.height(8.dp))
        for (ex in item.examples) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AudioButton(onClick = { play(ex.audio, ex.de, false) }, size = 30)
                LtrText(text = ex.de, size = 14, weight = FontWeight.Medium)
                Spacer(Modifier.size(6.dp))
                Text(text = ex.pron, fontSize = 13.sp, color = colors.der)
                Spacer(Modifier.weight(1f))
                Text(text = ex.ar, fontSize = 12.sp, color = colors.muted)
            }
        }
    }
}
