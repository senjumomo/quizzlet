package com.quizpulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.UiState
import com.quizpulse.app.data.BestScore
import com.quizpulse.app.ui.theme.QP

@Composable
fun HomeScreen(
    state: UiState,
    onMix: () -> Unit,
    onMissed: () -> Unit,
    onCategory: (String) -> Unit,
    onRetry: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSheet: () -> Unit,
) {
    val ready = state.questions.isNotEmpty()
    val counts = remember(state.questions) { state.questions.groupingBy { it.category }.eachCount() }
    val categories = remember(counts) {
        Looks.order.filter { it in counts || counts.isEmpty() } + (counts.keys - Looks.order.toSet()).sorted()
    }
    val full: androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }

    BoxWithConstraints(Modifier.fillMaxSize().background(QP.c.bg)) {
        val wide = maxWidth >= 600.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (wide) 4 else 2),
            contentPadding = PaddingValues(
                top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding(),
                bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding(),
            ),
        ) {
            item(span = full) { TopBar(state.soundOn, onToggleSound, onOpenSheet) }
            state.error?.let { item(span = full) { ErrorBar(it, onRetry) } }
            item(span = full) { MixTile(ready, onMix) }
            if (state.missedCount > 0) item(span = full) { MissedRow(state.missedCount, onMissed) }
            items(
                categories, key = { it },
                span = { GridItemSpan(if (it in FULL) maxLineSpan else if (wide && it in WIDE) 2 else 1) },
            ) { c -> CategoryTile(c, counts[c], state.bests[c], ready) { onCategory(c) } }
            item(span = full) {
                Text(
                    when {
                        ready -> "${plural(state.questions.size)}, live from the sheet"
                        state.error != null -> "No questions loaded yet."
                        else -> "Loading questions…"
                    },
                    color = QP.c.soft, fontSize = 14.sp, modifier = Modifier.padding(18.dp),
                )
            }
        }
    }
}

private val FULL = setOf(SCENARIOS, "Space")
private val WIDE = setOf("Mythology", "Entertainment")

@Composable
private fun TopBar(soundOn: Boolean, onToggleSound: () -> Unit, onOpenSheet: () -> Unit) {
    Row(Modifier.padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("QuizPulse", Modifier.weight(1f), color = QP.c.ink, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        IconButton(if (soundOn) "Mute sound" else "Turn sound on", onToggleSound) { SoundIcon(soundOn, QP.c.ink) }
        IconButton("Open the question sheet", onOpenSheet) { SheetIcon(QP.c.ink) }
    }
}

@Composable
private fun ErrorBar(message: String, onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(QP.Wrong).padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, Modifier.weight(1f), color = Color.White, fontSize = 16.sp)
        Box(
            Modifier.pressable(onClick = onRetry).clip(RoundedCornerShape(12.dp)).background(Color.White)
                .heightIn(min = 48.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) { Text("Retry", color = QP.Wrong, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Composable
private fun MixTile(enabled: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.pressable(enabled, onClick = onClick).fillMaxWidth().background(QP.c.mix)
            .padding(start = 16.dp, end = 14.dp, top = 20.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("A bit of everything", color = Color.White, fontSize = 34.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(18.dp))
            Box(Modifier.background(Color.White, RoundedCornerShape(16.dp)).padding(horizontal = 26.dp, vertical = 13.dp)) {
                Text("Play 10", color = InkFixed, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (pair in listOf("Mythology" to "Music", "Animals" to "Sports")) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Art(Looks.of(pair.first), 74.dp)
                    Art(Looks.of(pair.second), 74.dp)
                }
            }
        }
    }
}

@Composable
private fun MissedRow(count: Int, onClick: () -> Unit) {
    Column(Modifier.pressable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${plural(count)} you got wrong", Modifier.weight(1f), color = QP.c.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("Try again", color = QP.c.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
        HorizontalDivider(color = QP.c.line)
    }
}

@Composable
private fun CategoryTile(category: String, count: Int?, best: BestScore?, enabled: Boolean, onClick: () -> Unit) {
    val look = Looks.of(category)
    Box(
        Modifier.pressable(enabled, onClick = onClick).fillMaxWidth().heightIn(min = 158.dp)
            .background(look.ground).clipToBounds()
    ) {
        Art(look, 118.dp, Modifier.align(Alignment.BottomEnd).offset(x = 12.dp, y = 16.dp))
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(category, color = look.on, fontSize = 21.sp, lineHeight = 23.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (best != null) "Best ${best.score} of ${best.total}" else count?.let(::plural).orEmpty(),
                color = look.on, fontSize = 15.sp, modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
