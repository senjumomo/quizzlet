package com.quizpulse.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private class Particle(
    val w: Float,
    val h: Float,
    val color: Color,
    var vx: Float,
    var vy: Float,
    var rot: Float,
    val vRot: Float,
) {
    var dx = 0f
    var dy = 0f
}

private val COLORS = listOf(
    Color(0xFF1E4D3B),
    Color(0xFF3F7C61),
    Color(0xFFA66F24),
    Color(0xFFC9974C),
    Color(0xFFB4533C),
    Color(0xFFD7CBB8),
)
private const val FRAMES = 120

@Composable
fun ConfettiBurst(trigger: Any, modifier: Modifier = Modifier) {
    val particles = remember(trigger) {
        List(70) {
            Particle(
                w = Random.nextFloat() * 6f + 4f,
                h = Random.nextFloat() * 3.5f + 2.5f,
                color = COLORS.random(),
                vx = (Random.nextFloat() - 0.5f) * 11f,
                vy = -Random.nextFloat() * 8f - 3.5f,
                rot = Random.nextFloat() * 360f,
                vRot = (Random.nextFloat() - 0.5f) * 12f,
            )
        }
    }
    var frame by remember(trigger) { mutableIntStateOf(0) }

    LaunchedEffect(trigger) {
        var last = 0L
        var step = 0f
        while (frame < FRAMES) {
            withFrameNanos { now ->
                if (last == 0L) last = now
                step += (now - last) / 16_666_667f
                last = now
                var advanced = 0
                while (step >= 1f && frame + advanced < FRAMES) {
                    particles.forEach { p ->
                        p.dx += p.vx; p.dy += p.vy
                        p.vy += 0.28f
                        p.vx *= 0.985f
                        p.rot += p.vRot
                    }
                    advanced++
                    step -= 1f
                }
                frame += advanced
            }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        if (frame >= FRAMES) return@Canvas
        val alpha = if (frame > 75) (1f - (frame - 75) / 45f).coerceIn(0f, 1f) else 1f
        val origin = Offset(size.width / 2, size.height * 0.34f)
        particles.forEach { p ->
            val cx = origin.x + p.dx * density
            val cy = origin.y + p.dy * density
            val w = p.w * density
            val h = p.h * density
            rotate(p.rot, pivot = Offset(cx, cy)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(cx - w / 2f, cy - h / 2f),
                    size = Size(w, h),
                )
            }
        }
    }
}
