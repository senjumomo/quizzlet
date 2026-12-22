package com.quizpulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.ResultState
import com.quizpulse.app.ui.theme.QP

@Composable
fun ResultsScreen(
    r: ResultState,
    onReplayMissed: () -> Unit,
    onNewRound: () -> Unit,
    onShare: () -> Unit,
    onHome: () -> Unit,
) {
    val look = Looks.of(r.category)
    Column(Modifier.fillMaxSize().background(QP.c.bg).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().background(look.ground).clipToBounds().windowInsetsPadding(WindowInsets.statusBars), contentAlignment = Alignment.TopCenter) {
            Art(look, 150.dp, Modifier.align(Alignment.TopEnd).offset(x = 14.dp, y = 16.dp))
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 18.dp, vertical = 24.dp)) {
                Row {
                    Text("${r.score}", Modifier.alignByBaseline(), color = look.on, fontSize = 92.sp, lineHeight = 92.sp, fontWeight = FontWeight.ExtraBold)
                    Text(" of ${r.total}", Modifier.alignByBaseline(), color = look.on, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(r.message, Modifier.fillMaxWidth(.62f), color = look.on, fontSize = 20.sp, lineHeight = 26.sp)
                val time = if (r.seconds < 60) "${r.seconds}s" else "${r.seconds / 60}m ${r.seconds % 60}s"
                Text("Best streak ${r.bestStreak}, time $time", color = look.on, fontSize = 16.sp, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
                Row(
                    Modifier.clearAndSetSemantics { contentDescription = "${r.score} right, ${r.missed.size} wrong" },
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) { r.marks.forEach { Mark(it, look.on, Modifier.weight(1f).height(26.dp), radius = 7.dp) } }
            }
        }
        Column(
            Modifier.widthIn(max = 640.dp).fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 18.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val wide = Modifier.fillMaxWidth()
            val n = r.missed.size
            if (n > 0) BigButton(if (n == 1) "Replay the one you missed" else "Replay the $n you missed", onReplayMissed, wide)
            if (n > 0) BigButton("New round", onNewRound, wide, QP.c.fill, QP.c.ink) else BigButton("New round", onNewRound, wide)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("Share", onShare, Modifier.weight(1f), QP.c.fill, QP.c.ink)
                BigButton("All topics", onHome, Modifier.weight(1f), QP.c.fill, QP.c.ink)
            }
            if (n > 0) {
                Text("What you missed", color = QP.c.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 16.dp))
                r.missed.forEach { m ->
                    Column(Modifier.padding(top = 5.dp)) {
                        Text(m.question.question, color = QP.c.ink, fontSize = 17.sp, lineHeight = 24.sp)
                        Text(m.question.correctAnswer, color = QP.c.ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        Text(
                            m.picked, color = QP.c.soft, fontSize = 17.sp, textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(top = 2.dp).clearAndSetSemantics { contentDescription = "You said ${m.picked}" },
                        )
                        if (m.question.explanation.isNotEmpty()) {
                            Text(m.question.explanation, color = QP.c.ink, fontSize = 17.sp, lineHeight = 24.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                        HorizontalDivider(Modifier.padding(top = 15.dp), color = QP.c.line)
                    }
                }
            }
        }
    }
}
