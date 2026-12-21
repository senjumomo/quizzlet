package com.quizpulse.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.ui.theme.QP

/** Warm editorial paper canvas with subtle radial lighting. */
@Composable
fun GlowBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(QP.Bg)) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xD9FFFDF8), Color.Transparent),
                    center = Offset(size.width * 0.5f, -size.height * 0.05f),
                    radius = size.width * 1.1f,
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(QP.Accent.copy(alpha = 0.04f), Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.95f),
                    radius = size.width * 0.85f,
                )
            )
        }
        content()
    }
}

/** Clickable with a subtle press-scale micro-interaction. */
@Composable
fun Modifier.pressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    role: Role = Role.Button,
    onClick: () -> Unit,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) pressedScale else 1f, label = "press")
    return this
        .scale(scale)
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = { ArrowRightIcon() },
) {
    Row(
        modifier
            .fillMaxWidth()
            .shadow(10.dp, QP.RadiusControl, ambientColor = QP.Accent.copy(alpha = 0.25f), spotColor = QP.Accent.copy(alpha = 0.30f))
            .clip(QP.RadiusControl)
            .background(QP.Accent)
            .pressable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = Color(0xFFFFFEFC), fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp)
        if (trailing != null) {
            Spacer(Modifier.width(9.dp))
            trailing()
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(QP.RadiusControl)
            .background(QP.Surface)
            .border(1.dp, QP.BorderStrong, QP.RadiusControl)
            .pressable(pressedScale = 0.985f, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = QP.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun Modifier.paperCard(shape: Shape, bg: Color = QP.Surface, border: Color = QP.Border) =
    this.clip(shape).background(bg).border(1.dp, border, shape)

// ---- Crisp monochrome stroke icons matching the web UI ----

@Composable
fun ArrowRightIcon(size: Dp = 18.dp, color: Color = Color(0xFFFFFEFC)) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        drawLine(color, Offset(5 * s, 12 * s), Offset(19 * s, 12 * s), 2f * s, StrokeCap.Round)
        val p = Path().apply { moveTo(12 * s, 5 * s); lineTo(19 * s, 12 * s); lineTo(12 * s, 19 * s) }
        drawPath(p, color, style = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun BackChevronIcon(size: Dp = 18.dp, color: Color = QP.InkSecondary) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val p = Path().apply { moveTo(15 * s, 18 * s); lineTo(9 * s, 12 * s); lineTo(15 * s, 6 * s) }
        drawPath(p, color, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun BrandClockIcon(size: Dp = 16.dp, color: Color = Color(0xFFFFFEFC)) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color, 8.5f * s, Offset(12 * s, 12 * s), style = st)
        val hands = Path().apply { moveTo(12 * s, 7.5f * s); lineTo(12 * s, 12 * s); lineTo(15 * s, 14 * s) }
        drawPath(hands, color, style = st)
    }
}

@Composable
fun SoundIcon(on: Boolean, size: Dp = 17.dp, color: Color = QP.InkSecondary) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val speaker = Path().apply {
            moveTo(11 * s, 5 * s); lineTo(6 * s, 9 * s); lineTo(2 * s, 9 * s); lineTo(2 * s, 15 * s)
            lineTo(6 * s, 15 * s); lineTo(11 * s, 19 * s); close()
        }
        drawPath(speaker, color, style = st)
        if (on) {
            drawArc(color, -45f, 90f, false, Offset(5.5f * s, 5.5f * s), Size(13f * s, 13f * s), style = st)
            drawArc(color, -45f, 90f, false, Offset(1.5f * s, 1.5f * s), Size(21f * s, 21f * s), style = st)
        } else {
            drawLine(color, Offset(22 * s, 9 * s), Offset(16 * s, 15 * s), 1.8f * s, StrokeCap.Round)
            drawLine(color, Offset(16 * s, 9 * s), Offset(22 * s, 15 * s), 1.8f * s, StrokeCap.Round)
        }
    }
}

@Composable
fun SheetIcon(size: Dp = 17.dp, color: Color = QP.InkSecondary) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(color, Offset(3 * s, 4 * s), Size(18 * s, 16 * s), CornerRadius(2 * s), style = st)
        drawLine(color, Offset(3 * s, 10 * s), Offset(21 * s, 10 * s), 1.8f * s)
        drawLine(color, Offset(9 * s, 10 * s), Offset(9 * s, 20 * s), 1.8f * s)
    }
}

@Composable
fun ShareIcon(size: Dp = 17.dp, color: Color = QP.Ink) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val tray = Path().apply {
            moveTo(4 * s, 12 * s); lineTo(4 * s, 20 * s); lineTo(20 * s, 20 * s); lineTo(20 * s, 12 * s)
        }
        drawPath(tray, color, style = st)
        val arrow = Path().apply { moveTo(8 * s, 6 * s); lineTo(12 * s, 2 * s); lineTo(16 * s, 6 * s) }
        drawPath(arrow, color, style = st)
        drawLine(color, Offset(12 * s, 2 * s), Offset(12 * s, 15 * s), 1.8f * s, StrokeCap.Round)
    }
}

@Composable
fun ReplayIcon(size: Dp = 17.dp, color: Color = Color(0xFFFFFEFC)) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawArc(color, -45f, 300f, false, Offset(3 * s, 3 * s), Size(18 * s, 18 * s), style = st)
        val head = Path().apply { moveTo(21 * s, 3 * s); lineTo(21 * s, 9 * s); lineTo(15 * s, 9 * s) }
        drawPath(head, color, style = st)
    }
}

@Composable
fun CheckIcon(size: Dp = 17.dp, color: Color = QP.Correct) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val p = Path().apply { moveTo(20 * s, 6 * s); lineTo(9 * s, 17 * s); lineTo(4 * s, 12 * s) }
        drawPath(p, color, style = Stroke(2.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CrossIcon(size: Dp = 17.dp, color: Color = QP.Wrong) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        drawLine(color, Offset(18 * s, 6 * s), Offset(6 * s, 18 * s), 2.2f * s, StrokeCap.Round)
        drawLine(color, Offset(6 * s, 6 * s), Offset(18 * s, 18 * s), 2.2f * s, StrokeCap.Round)
    }
}

@Composable
fun FlameIcon(size: Dp = 14.dp, color: Color = QP.InkTertiary) {
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val p = Path().apply {
            moveTo(12 * s, 2 * s)
            cubicTo(12.5f * s, 5.5f * s, 10 * s, 7.5f * s, 10 * s, 11 * s)
            cubicTo(10 * s, 13.2f * s, 11.8f * s, 15 * s, 14 * s, 15 * s)
            cubicTo(16.2f * s, 15 * s, 18 * s, 13.2f * s, 18 * s, 11 * s)
            cubicTo(18 * s, 9 * s, 17 * s, 7.5f * s, 16 * s, 6 * s)
            cubicTo(17.5f * s, 7 * s, 19 * s, 9.5f * s, 19 * s, 12.5f * s)
            cubicTo(19 * s, 16.4f * s, 15.9f * s, 19.5f * s, 12 * s, 19.5f * s)
            cubicTo(8.1f * s, 19.5f * s, 5 * s, 16.4f * s, 5 * s, 12.5f * s)
            cubicTo(5 * s, 8 * s, 8.5f * s, 5.5f * s, 12 * s, 2 * s)
            close()
        }
        drawPath(p, color, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Category monochrome stroke icon matching the web app. */
@Composable
fun CategoryIcon(name: String, active: Boolean, size: Dp = 15.dp) {
    val key = name.lowercase().trim()
    val color = if (active) Color(0xFFFFFEFC) else QP.InkSecondary
    Canvas(Modifier.size(size)) {
        val s = this.size.width / 24f
        val st = Stroke(1.8f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (key) {
            "" -> {
                drawRoundRect(color, Offset(3 * s, 3 * s), Size(7 * s, 7 * s), CornerRadius(1.5f * s), style = st)
                drawRoundRect(color, Offset(14 * s, 3 * s), Size(7 * s, 7 * s), CornerRadius(1.5f * s), style = st)
                drawRoundRect(color, Offset(3 * s, 14 * s), Size(7 * s, 7 * s), CornerRadius(1.5f * s), style = st)
                drawRoundRect(color, Offset(14 * s, 14 * s), Size(7 * s, 7 * s), CornerRadius(1.5f * s), style = st)
            }
            "animals" -> {
                drawCircle(color, 2 * s, Offset(11 * s, 4 * s), style = st)
                drawCircle(color, 2 * s, Offset(18 * s, 8 * s), style = st)
                drawCircle(color, 2 * s, Offset(20 * s, 16 * s), style = st)
                drawCircle(color, 5 * s, Offset(9 * s, 15 * s), style = st)
            }
            "food & drink" -> {
                drawRoundRect(color, Offset(3 * s, 8 * s), Size(14 * s, 11 * s), CornerRadius(3 * s), style = st)
                drawArc(color, -90f, 180f, false, Offset(14 * s, 9 * s), Size(7 * s, 7 * s), style = st)
                drawLine(color, Offset(7 * s, 3 * s), Offset(7 * s, 5 * s), 1.8f * s, StrokeCap.Round)
                drawLine(color, Offset(11 * s, 3 * s), Offset(11 * s, 5 * s), 1.8f * s, StrokeCap.Round)
            }
            "geography" -> {
                val p = Path().apply {
                    moveTo(3 * s, 6 * s); lineTo(9 * s, 3 * s); lineTo(15 * s, 6 * s); lineTo(21 * s, 3 * s)
                    lineTo(21 * s, 18 * s); lineTo(15 * s, 21 * s); lineTo(9 * s, 18 * s); lineTo(3 * s, 21 * s); close()
                }
                drawPath(p, color, style = st)
                drawLine(color, Offset(9 * s, 3 * s), Offset(9 * s, 18 * s), 1.8f * s)
                drawLine(color, Offset(15 * s, 6 * s), Offset(15 * s, 21 * s), 1.8f * s)
            }
            "literature" -> {
                val left = Path().apply {
                    moveTo(2 * s, 4 * s); lineTo(9 * s, 4 * s); lineTo(12 * s, 7 * s); lineTo(12 * s, 20 * s)
                    lineTo(9 * s, 18 * s); lineTo(2 * s, 18 * s); close()
                }
                val right = Path().apply {
                    moveTo(22 * s, 4 * s); lineTo(15 * s, 4 * s); lineTo(12 * s, 7 * s); lineTo(12 * s, 20 * s)
                    lineTo(15 * s, 18 * s); lineTo(22 * s, 18 * s); close()
                }
                drawPath(left, color, style = st)
                drawPath(right, color, style = st)
            }
            "music" -> {
                val p = Path().apply { moveTo(9 * s, 18 * s); lineTo(9 * s, 5 * s); lineTo(21 * s, 3 * s); lineTo(21 * s, 16 * s) }
                drawPath(p, color, style = st)
                drawCircle(color, 3 * s, Offset(6 * s, 18 * s), style = st)
                drawCircle(color, 3 * s, Offset(18 * s, 16 * s), style = st)
            }
            "sports" -> {
                drawCircle(color, 9 * s, Offset(12 * s, 12 * s), style = st)
                drawLine(color, Offset(3 * s, 12 * s), Offset(21 * s, 12 * s), 1.8f * s)
                drawLine(color, Offset(12 * s, 3 * s), Offset(12 * s, 21 * s), 1.8f * s)
            }
            "mythology" -> {
                val p = Path().apply {
                    moveTo(13 * s, 2 * s); lineTo(4 * s, 14 * s); lineTo(12 * s, 14 * s)
                    lineTo(11 * s, 22 * s); lineTo(20 * s, 10 * s); lineTo(12 * s, 10 * s); close()
                }
                drawPath(p, color, style = st)
            }
            "science" -> {
                drawLine(color, Offset(9 * s, 3 * s), Offset(15 * s, 3 * s), 1.8f * s, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(10 * s, 3 * s); lineTo(10 * s, 10 * s); lineTo(5 * s, 20 * s)
                    lineTo(19 * s, 20 * s); lineTo(14 * s, 10 * s); lineTo(14 * s, 3 * s)
                }
                drawPath(p, color, style = st)
                drawLine(color, Offset(7.5f * s, 15 * s), Offset(16.5f * s, 15 * s), 1.8f * s)
            }
            "history" -> {
                drawLine(color, Offset(3 * s, 20 * s), Offset(21 * s, 20 * s), 1.8f * s, StrokeCap.Round)
                drawLine(color, Offset(6 * s, 10 * s), Offset(6 * s, 18 * s), 1.8f * s)
                drawLine(color, Offset(10 * s, 10 * s), Offset(10 * s, 18 * s), 1.8f * s)
                drawLine(color, Offset(14 * s, 10 * s), Offset(14 * s, 18 * s), 1.8f * s)
                drawLine(color, Offset(18 * s, 10 * s), Offset(18 * s, 18 * s), 1.8f * s)
                val roof = Path().apply { moveTo(12 * s, 3 * s); lineTo(3 * s, 8 * s); lineTo(21 * s, 8 * s); close() }
                drawPath(roof, color, style = st)
            }
            "general knowledge" -> {
                drawCircle(color, 9 * s, Offset(12 * s, 12 * s), style = st)
                drawLine(color, Offset(3 * s, 12 * s), Offset(21 * s, 12 * s), 1.6f * s)
                drawOval(color, Offset(8 * s, 3 * s), Size(8 * s, 18 * s), style = st)
            }
            "entertainment" -> {
                drawRoundRect(color, Offset(2 * s, 4 * s), Size(20 * s, 16 * s), CornerRadius(2 * s), style = st)
                drawLine(color, Offset(7 * s, 4 * s), Offset(7 * s, 20 * s), 1.8f * s)
                drawLine(color, Offset(17 * s, 4 * s), Offset(17 * s, 20 * s), 1.8f * s)
                drawLine(color, Offset(2 * s, 12 * s), Offset(22 * s, 12 * s), 1.8f * s)
            }
            "video games" -> {
                drawRoundRect(color, Offset(2 * s, 7 * s), Size(20 * s, 11 * s), CornerRadius(4 * s), style = st)
                drawLine(color, Offset(7 * s, 12.5f * s), Offset(11 * s, 12.5f * s), 1.8f * s, StrokeCap.Round)
                drawLine(color, Offset(9 * s, 10.5f * s), Offset(9 * s, 14.5f * s), 1.8f * s, StrokeCap.Round)
                drawCircle(color, 1 * s, Offset(15.5f * s, 11.5f * s))
                drawCircle(color, 1 * s, Offset(17.5f * s, 13.5f * s))
            }
            "series" -> {
                drawRoundRect(color, Offset(3 * s, 7 * s), Size(18 * s, 13 * s), CornerRadius(2 * s), style = st)
                val ant = Path().apply { moveTo(8 * s, 3 * s); lineTo(12 * s, 7 * s); lineTo(16 * s, 3 * s) }
                drawPath(ant, color, style = st)
            }
            "cryptids" -> {
                val p = Path().apply {
                    moveTo(5 * s, 19 * s); lineTo(5 * s, 10 * s)
                    cubicTo(5 * s, 5.5f * s, 8 * s, 3 * s, 12 * s, 3 * s)
                    cubicTo(16 * s, 3 * s, 19 * s, 5.5f * s, 19 * s, 10 * s)
                    lineTo(19 * s, 19 * s); lineTo(16 * s, 17 * s); lineTo(12 * s, 19 * s); lineTo(8 * s, 17 * s); close()
                }
                drawPath(p, color, style = st)
                drawCircle(color, 1.1f * s, Offset(9.5f * s, 10.5f * s))
                drawCircle(color, 1.1f * s, Offset(14.5f * s, 10.5f * s))
            }
            else -> {
                drawCircle(color, 8 * s, Offset(12 * s, 12 * s), style = st)
                drawCircle(color, 3 * s, Offset(12 * s, 12 * s), style = st)
            }
        }
    }
}

/** Extends a child's drawing horizontally past its parent's padding (for edge-to-edge scrims). */
fun Modifier.bleedHorizontal(amount: Dp) = this.layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra)
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}
