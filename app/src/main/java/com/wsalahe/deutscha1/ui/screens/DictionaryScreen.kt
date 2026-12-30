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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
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
import com.wsalahe.deutscha1.data.ProgressStore
import com.wsalahe.deutscha1.data.Word
import com.wsalahe.deutscha1.ui.components.ArticleChip
import com.wsalahe.deutscha1.ui.components.AudioButton
import com.wsalahe.deutscha1.ui.components.ExpandChevron
import com.wsalahe.deutscha1.ui.components.LtrText
import com.wsalahe.deutscha1.ui.components.Muted
import com.wsalahe.deutscha1.ui.components.PinButton
import com.wsalahe.deutscha1.ui.components.SlowButton
import com.wsalahe.deutscha1.ui.components.StarButton
import com.wsalahe.deutscha1.ui.components.Tag
import com.wsalahe.deutscha1.ui.theme.LocalAppColors

@Composable
fun DictionaryScreen(repo: ContentRepo, store: ProgressStore, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("الكل") }

    val filtered = remember(query, filter, store.learned, store.favourites) {
        val base = when (filter) {
            "كلماتي" -> repo.words.filter { store.learned.contains(it.id) }
            "المفضلة" -> repo.words.filter { store.favourites.contains(it.id) }
            else -> repo.words
        }
        if (query.isBlank()) base else base.filter {
            it.word.contains(query, true) || it.ar.contains(query) || it.en.contains(query, true) || it.pron.contains(query)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("دوّر بالألماني أو العربي") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (option in listOf("الكل", "كلماتي", "المفضلة")) {
                val selected = filter == option
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) colors.der.copy(alpha = 0.18f) else colors.cardAlt)
                        .clickable { filter = option }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = option,
                        fontSize = 12.sp,
                        color = if (selected) colors.der else colors.muted,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Muted(text = filtered.size.toString() + " كلمة")
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { word ->
                WordCard(word, store, play)
            }
        }
    }
}

@Composable
private fun WordCard(word: Word, store: ProgressStore, play: (String, String, Boolean) -> Unit) {
    val colors = LocalAppColors.current
    var open by remember(word.id) { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .clickable { open = !open }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArticleChip(word.article)
            Spacer(Modifier.size(6.dp))
            LtrText(text = word.word, size = 17, weight = FontWeight.SemiBold)
            Spacer(Modifier.size(6.dp))
            AudioButton(onClick = { play(word.audioId, word.full, false) })
            Spacer(Modifier.weight(1f))
            PinButton(on = store.pinned.contains(word.id)) { store.togglePinned(word.id) }
            StarButton(on = store.favourites.contains(word.id)) { store.toggleFavourite(word.id) }
            ExpandChevron(open)
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = word.ar, fontSize = 14.sp, modifier = Modifier.weight(1f, fill = false))
            Spacer(Modifier.size(8.dp))
            Tag(text = word.en, color = colors.muted)
        }
        if (open) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Muted(text = "النطق: " + word.pron, size = 13)
                Spacer(Modifier.size(6.dp))
                SlowButton(onClick = { play(word.audioId, word.full, true) })
            }
            if (word.plural.isNotEmpty() && word.plural != word.word) {
                Spacer(Modifier.height(4.dp))
                Muted(text = "الجمع: " + word.plural)
            }
            if (word.exDe.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioButton(onClick = { play(word.exampleAudioId, word.exDe, false) })
                    LtrText(text = word.exDe, size = 13)
                }
                Text(text = word.exAr, fontSize = 12.sp, color = colors.muted)
            }
        }
    }
}
