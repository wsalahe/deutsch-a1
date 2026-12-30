package com.wsalahe.deutscha1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.data.Verb
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.ExpandChevron
import com.wsalahe.deutscha1.ui.components.Divider
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.SlowButton
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

private val pronouns = listOf("ich", "du", "er/sie/es", "wir", "ihr", "sie/Sie")
private val pronounPron = listOf("إش", "دو", "إير / زي / إس", "فير", "إير", "زي")

@Composable
fun VerbsScreen(repo: ContentRepo, store: ProgressStore, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column {
                Text(text = "الأفعال", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Muted(text = repo.verbs.size.toString() + " فعل A1 — مضارع وماضي تام وماضي بسيط، وصوت لكل صيغة")
            }
        }
        items(repo.verbs, key = { it.id }) { verb ->
            VerbCard(verb, play)
        }
    }
}

@Composable
private fun VerbCard(verb: Verb, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    var open by remember(verb.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .clickable { open = !open }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LtrText(text = verb.inf, size = 17, weight = FontWeight.SemiBold)
            Spacer(Modifier.size(6.dp))
            AudioButton(onClick = { play(verb.audioId, verb.inf, false) })
            if (verb.prep.isNotEmpty()) {
                Spacer(Modifier.size(4.dp))
                Tag(text = verb.prep, color = colors.prep)
            }
            Spacer(Modifier.weight(1f))
            Muted(text = verb.ar, size = 13)
            Spacer(Modifier.size(2.dp))
            ExpandChevron(open)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Muted(text = "الماضي: " + verb.praet, size = 12)
            Spacer(Modifier.size(10.dp))
            Muted(text = "التام: " + verb.perfekt, size = 12)
        }
        if (open) {
            Spacer(Modifier.height(12.dp))
            Divider()
            Spacer(Modifier.height(10.dp))
            Text(text = "المضارع", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.der)
            Spacer(Modifier.height(6.dp))
            for (i in verb.present.indices) {
                val form = verb.present[i]
                val pron = if (i < verb.pronPresent.size) verb.pronPresent[i] else ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.width(96.dp)) {
                        LtrText(text = pronouns.getOrElse(i) { "" }, size = 12, color = colors.muted, maxLines = 1)
                        Text(
                            text = pronounPron.getOrElse(i) { "" },
                            fontSize = 11.sp,
                            color = colors.muted
                        )
                    }
                    Spacer(Modifier.size(6.dp))
                    LtrText(text = form, size = 15, weight = FontWeight.Medium)
                    Spacer(Modifier.weight(1f))
                    if (pron.isNotEmpty()) {
                        Muted(text = pron, size = 12)
                        Spacer(Modifier.size(4.dp))
                    }
                    AudioButton(
                        onClick = { play(verb.id + "_p" + (i + 1), form, false) },
                        size = 36
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Divider()
            Spacer(Modifier.height(10.dp))
            FormRow("الماضي البسيط", verb.praet, verb.pronPraet, verb.id + "_prt", play)
            FormRow("الماضي التام", verb.perfekt, verb.pronPf, verb.id + "_pf", play)
            if (verb.exDe.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioButton(onClick = { play(verb.exampleAudioId, verb.exDe, false) })
                    SlowButton(onClick = { play(verb.exampleAudioId, verb.exDe, true) })
                    Spacer(Modifier.size(6.dp))
                    LtrText(text = verb.exDe, size = 13)
                }
                Text(text = verb.exAr, fontSize = 12.sp, color = colors.muted)
            }
        }
    }
}

@Composable
private fun FormRow(label: String, value: String, pron: String, audioId: String, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = colors.muted)
        Spacer(Modifier.size(8.dp))
        LtrText(text = value, size = 15, weight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        if (pron.isNotEmpty()) {
            Muted(text = pron, size = 12)
            Spacer(Modifier.size(4.dp))
        }
        AudioButton(onClick = { play(audioId, value, false) }, size = 36)
    }
}
