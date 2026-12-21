package com.quizpulse.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.ResultState
import com.quizpulse.app.ui.theme.QP

private fun formatDuration(seconds: Long): String =
    if (seconds < 60) "${seconds}s" else "${seconds / 60}m ${seconds % 60}s"

@Composable
fun ResultsScreen(result: ResultState, onReplay: () -> Unit, onShare: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(10.dp, QP.RadiusCard, ambientColor = QP.Ink.copy(alpha = 0.05f), spotColor = QP.Ink.copy(alpha = 0.08f))
                .paperCard(QP.RadiusCard)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScoreGauge(result)
            Spacer(Modifier.height(22.dp))
            Text(
                result.title,
                color = QP.Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 30.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                result.description,
                color = QP.InkSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
            if (result.bestLine.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    result.bestLine,
                    color = QP.Brass,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(QP.Border))
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StatCell("${result.accuracy}%", "ACCURACY", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(34.dp).background(QP.Border))
                StatCell("${result.maxStreak}", "BEST STREAK", Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(34.dp).background(QP.Border))
                StatCell(formatDuration(result.seconds), "TIME", Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(18.dp))
        PrimaryButton("New Round", onReplay, trailing = { ReplayIcon() })
        Spacer(Modifier.height(10.dp))
        SecondaryButton("Share Result", onShare, leading = { ShareIcon(color = QP.Ink) })
    }
}

@Composable
private fun ScoreGauge(result: ResultState) {
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(result) {
        sweep.snapTo(0f)
        sweep.animateTo(result.accuracy / 100f, tween(950, delayMillis = 80, easing = FastOutSlowInEasing))
    }
    val ringColor = when {
        result.accuracy >= 80 -> QP.Accent
        result.accuracy >= 50 -> QP.Brass
        else -> QP.Wrong
    }
    Box(Modifier.size(164.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val inset = 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val tl = Offset(inset, inset)
            drawArc(QP.BgSubtle, 0f, 360f, false, tl, arcSize, style = Stroke(stroke))
            rotate(-90f) {
                drawArc(
                    color = ringColor,
                    startAngle = 0f,
                    sweepAngle = 360f * sweep.value,
                    useCenter = false,
                    topLeft = tl,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${result.accuracy}%",
                color = QP.Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 38.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-1).sp,
            )
            Text(
                "${result.score} OF ${result.total}",
                color = QP.InkTertiary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.9.sp,
            )
        }
    }
}

@Composable
private fun StatCell(value: String, title: String, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = QP.Ink, fontFamily = FontFamily.Serif, fontSize = 22.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(2.dp))
        Text(title, color = QP.InkTertiary, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
    }
}
