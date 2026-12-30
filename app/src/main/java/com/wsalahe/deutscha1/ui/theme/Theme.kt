package com.wsalahe.deutscha1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val DerBlue = Color(0xFF4F8DF7)
val DieRed = Color(0xFFFF6B81)
val DasGreen = Color(0xFF35C48A)
val PrepYellow = Color(0xFFF2C14E)

data class AppColors(
    val der: Color,
    val die: Color,
    val das: Color,
    val prep: Color,
    val good: Color,
    val card: Color,
    val cardAlt: Color,
    val muted: Color,
    val outline: Color,
    val gold: Color
)

private val DarkColors = AppColors(
    der = DerBlue, die = DieRed, das = DasGreen, prep = PrepYellow, good = DasGreen,
    card = Color(0xFF171E33), cardAlt = Color(0xFF212A44), muted = Color(0xFF8D97AE),
    outline = Color(0xFF2A3554), gold = Color(0xFFF2C14E)
)

private val LightColors = AppColors(
    der = Color(0xFF2A6BE0), die = Color(0xFFD93A56), das = Color(0xFF12885C),
    prep = Color(0xFFB07C00), good = Color(0xFF12885C), card = Color(0xFFFFFFFF),
    cardAlt = Color(0xFFEDF1F9), muted = Color(0xFF667085), outline = Color(0xFFD7DEEB),
    gold = Color(0xFFB07C00)
)

val LocalAppColors = staticCompositionLocalOf { DarkColors }

private val DarkScheme = darkColorScheme(
    primary = DerBlue,
    onPrimary = Color.White,
    secondary = DasGreen,
    onSecondary = Color(0xFF06251A),
    tertiary = DieRed,
    background = Color(0xFF0B1020),
    onBackground = Color(0xFFE7ECF5),
    surface = Color(0xFF141A2E),
    onSurface = Color(0xFFE7ECF5),
    surfaceVariant = Color(0xFF212A44),
    onSurfaceVariant = Color(0xFFB9C2D6),
    outline = Color(0xFF2A3554)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2A6BE0),
    onPrimary = Color.White,
    secondary = Color(0xFF12885C),
    onSecondary = Color.White,
    tertiary = Color(0xFFD93A56),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF11151F),
    surface = Color.White,
    onSurface = Color(0xFF11151F),
    surfaceVariant = Color(0xFFEDF1F9),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFD7DEEB)
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppColors provides if (dark) DarkColors else LightColors) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            content = content
        )
    }
}

fun articleColor(article: String, colors: AppColors): Color = when (article) {
    "der" -> colors.der
    "die" -> colors.die
    "das" -> colors.das
    else -> colors.muted
}
