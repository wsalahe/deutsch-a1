package com.wsalahe.deutscha1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wsalahe.deutscha1.ui.theme.LocalAppColors
import com.wsalahe.deutscha1.ui.theme.articleColor

@Composable
fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    size: Int = 16,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Color.Unspecified,
    maxLines: Int = 4
) {
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        style = TextStyle(
            textDirection = TextDirection.Ltr,
            fontSize = size.sp,
            fontWeight = weight,
            color = color
        )
    )
}

@Composable
fun ArticleChip(article: String, modifier: Modifier = Modifier) {
    if (article.isEmpty()) return
    val colors = LocalAppColors.current
    val c = articleColor(article, colors)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        LtrText(text = article, size = 13, weight = FontWeight.SemiBold, color = c, maxLines = 1)
    }
}

@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, fontSize = 12.sp, color = color)
    }
}

@Composable
fun AudioButton(onClick: () -> Unit, size: Int = 44) {
    val colors = LocalAppColors.current
    IconButton(onClick = onClick, modifier = Modifier.size(size.dp)) {
        Icon(
            imageVector = Icons.Filled.VolumeUp,
            contentDescription = "استماع",
            tint = colors.der,
            modifier = Modifier.size((size - 16).dp)
        )
    }
}

@Composable
fun SlowButton(onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.cardAlt)
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        LtrText(text = "0.6x", size = 11, color = colors.muted, maxLines = 1)
    }
}

@Composable
fun StarButton(on: Boolean, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(
            imageVector = if (on) Icons.Filled.Star else Icons.Filled.StarBorder,
            contentDescription = "مفضلة",
            tint = if (on) colors.gold else colors.muted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun PinButton(on: Boolean, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(
            imageVector = Icons.Filled.PushPin,
            contentDescription = "ثبّت للمراجعة",
            tint = if (on) colors.die else colors.muted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ExpandChevron(open: Boolean) {
    val colors = LocalAppColors.current
    Text(
        text = if (open) "▴" else "▾",
        fontSize = 16.sp,
        color = colors.muted
    )
}

@Composable
fun SectionTitle(text: String, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        if (trailing != null) trailing()
    }
}

@Composable
fun ActivityDots(days: List<Boolean>, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (active in days) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (active) colors.good else colors.cardAlt)
            )
        }
    }
}

@Composable
fun CardSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(colors.card)
            .padding(16.dp)
    ) {
        Column { content() }
    }
}

@Composable
fun VSpace(h: Int) {
    Spacer(modifier = Modifier.height(h.dp))
}

@Composable
fun HSpace(w: Int) {
    Spacer(modifier = Modifier.width(w.dp))
}

@Composable
fun Muted(text: String, size: Int = 12) {
    val colors = LocalAppColors.current
    Text(text = text, fontSize = size.sp, color = colors.muted)
}

@Composable
fun Divider() {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(colors.outline)
    )
}

@Composable
fun ProgressBar(value: Float, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(colors.cardAlt)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(value.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.der)
        )
    }
}
