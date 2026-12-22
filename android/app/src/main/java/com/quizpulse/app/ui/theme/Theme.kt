package com.quizpulse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.quizpulse.app.R

val Gabarito = FontFamily(
    Font(R.font.gabarito_medium, FontWeight.Medium),
    Font(R.font.gabarito_bold, FontWeight.Bold),
    Font(R.font.gabarito_extrabold, FontWeight.ExtraBold),
)

class Palette(val bg: Color, val ink: Color, val soft: Color, val line: Color, val fill: Color, val mix: Color)

private val Light = Palette(
    bg = Color.White, ink = Color(0xFF1B1622), soft = Color(0xFF5D5668),
    line = Color(0xFFDCD7E3), fill = Color(0xFFF1EEF5), mix = Color(0xFF1B1622),
)
private val Dark = Palette(
    bg = Color(0xFF17141D), ink = Color(0xFFF7F4FB), soft = Color(0xFFB9B1C6),
    line = Color(0xFF3D3648), fill = Color(0xFF292333), mix = Color(0xFF30263F),
)

private val LocalPalette = staticCompositionLocalOf { Light }

/** Neutral colours follow the system theme; category colours live in Looks.kt and are fixed. */
object QP {
    val c: Palette @Composable get() = LocalPalette.current
    val Right = Color(0xFF0C7A43)
    val Wrong = Color(0xFFB3172F)
}

@Composable
fun QuizPulseTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val p = if (dark) Dark else Light
    val scheme = if (dark) darkColorScheme(background = p.bg, surface = p.bg, onSurface = p.ink, onBackground = p.ink)
    else lightColorScheme(background = p.bg, surface = p.bg, onSurface = p.ink, onBackground = p.ink)
    val base = Typography()
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(
            colorScheme = scheme,
            // Text() inherits bodyLarge, so this sets the app-wide face.
            typography = base.copy(
                bodyLarge = base.bodyLarge.copy(
                    fontFamily = Gabarito, fontWeight = FontWeight.Medium,
                    letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified,
                    lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified,
                ),
            ),
            content = content,
        )
    }
}
