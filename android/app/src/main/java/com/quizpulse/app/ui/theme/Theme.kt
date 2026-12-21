package com.quizpulse.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object QP {
    val Bg = Color(0xFFF6F2EB)
    val BgSubtle = Color(0xFFEEE8DE)
    val Surface = Color(0xFFFFFEFC)
    val SurfaceMuted = Color(0xFFF2EDE4)

    val Border = Color(0xFFE5DDD1)
    val BorderStrong = Color(0xFFD3C9BA)

    val Ink = Color(0xFF191715)
    val InkSecondary = Color(0xFF5C554E)
    val InkTertiary = Color(0xFF8C8278)

    val Accent = Color(0xFF1E4D3B)
    val AccentSoft = Color(0xFFEAF2EE)

    val Brass = Color(0xFFA66F24)
    val BrassSoft = Color(0xFFFAF3E6)
    val BrassBorder = Color(0xFFE8D2AD)

    val Correct = Color(0xFF1E6B4B)
    val CorrectBg = Color(0xFFEDF6F1)
    val CorrectBorder = Color(0xFF8EC4AA)

    val Wrong = Color(0xFFA63232)
    val WrongBg = Color(0xFFFCF1F1)
    val WrongBorder = Color(0xFFDFA3A3)

    val DiffEasy = Color(0xFF2E6F52)
    val DiffMed = Color(0xFFA66F24)
    val DiffHard = Color(0xFFA63232)

    val RadiusCard = RoundedCornerShape(18.dp)
    val RadiusControl = RoundedCornerShape(12.dp)
    val RadiusSm = RoundedCornerShape(9.dp)
    val Pill = RoundedCornerShape(50)
}

@Composable
fun QuizPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = QP.Accent,
            secondary = QP.Brass,
            background = QP.Bg,
            surface = QP.Surface,
            onPrimary = Color(0xFFFFFEFC),
            onBackground = QP.Ink,
            onSurface = QP.Ink,
            error = QP.Wrong,
        ),
        content = content,
    )
}
