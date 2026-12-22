package com.quizpulse.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.ui.theme.QP

/** Clickable with a small press-scale. */
@Composable
fun Modifier.pressable(enabled: Boolean = true, pressedScale: Float = 0.98f, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) pressedScale else 1f, label = "press")
    return this
        .scale(scale)
        .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bg: Color = QP.c.ink,
    fg: Color = QP.c.bg,
) {
    Box(
        modifier
            .pressable(onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = fg, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun Art(look: Look, size: Dp, modifier: Modifier = Modifier, alpha: Float = 1f) {
    Image(look.art, contentDescription = null, modifier = modifier.size(size).alpha(alpha))
}

/** One segment per question: filled when right, hollow when wrong or still to come. */
@Composable
fun Mark(right: Boolean, color: Color, modifier: Modifier, radius: Dp = 4.dp, alpha: Float = 1f) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.alpha(alpha).then(if (right) Modifier.background(color, shape) else Modifier.border(2.dp, color, shape)))
}

@Composable
fun IconButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: @Composable () -> Unit) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .pressable(pressedScale = 0.92f, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { icon() }
}

@Composable
private fun Icon24(size: Dp = 24.dp, draw: DrawScope.(s: Float) -> Unit) {
    Canvas(Modifier.size(size)) { draw(this.size.width / 24f) }
}

private fun stroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun poly(s: Float, vararg xy: Float) = Path().apply {
    moveTo(xy[0] * s, xy[1] * s)
    for (i in 2 until xy.size step 2) lineTo(xy[i] * s, xy[i + 1] * s)
}

@Composable
fun CrossIcon(color: Color) = Icon24 { s ->
    drawPath(poly(s, 5f, 5f, 19f, 19f), color, style = stroke(3 * s))
    drawPath(poly(s, 19f, 5f, 5f, 19f), color, style = stroke(3 * s))
}

@Composable
fun CheckIcon(color: Color) = Icon24 { s -> drawPath(poly(s, 4f, 13f, 9f, 18f, 20f, 6f), color, style = stroke(3 * s)) }

@Composable
fun SheetIcon(color: Color) = Icon24(22.dp) { s ->
    drawPath(poly(s, 3f, 4f, 21f, 4f, 21f, 20f, 3f, 20f).apply { close() }, color, style = stroke(2.4f * s))
    drawPath(poly(s, 3f, 10f, 21f, 10f), color, style = stroke(2.4f * s))
    drawPath(poly(s, 9f, 10f, 9f, 20f), color, style = stroke(2.4f * s))
}

@Composable
fun SoundIcon(on: Boolean, color: Color) = Icon24 { s ->
    val speaker = poly(s, 11f, 5f, 6f, 9f, 2f, 9f, 2f, 15f, 6f, 15f, 11f, 20f).apply { close() }
    drawPath(speaker, color)
    drawPath(speaker, color, style = stroke(2.4f * s))
    if (on) {
        for (r in listOf(5f, 10f)) {
            drawArc(
                color, -45f, 90f, false, Offset((12 - r) * s, (12 - r) * s),
                androidx.compose.ui.geometry.Size(2 * r * s, 2 * r * s), style = stroke(2.4f * s),
            )
        }
    } else {
        drawPath(poly(s, 22f, 9f, 16f, 15f), color, style = stroke(2.4f * s))
        drawPath(poly(s, 16f, 9f, 22f, 15f), color, style = stroke(2.4f * s))
    }
}

fun plural(n: Int) = if (n == 1) "1 question" else "$n questions"
