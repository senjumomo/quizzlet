package com.quizpulse.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.data.Config
import com.quizpulse.app.data.RoundOptions
import com.quizpulse.app.ui.theme.QP

/** Contents of the bottom sheet: topic, difficulty and length, each with live counts. */
@Composable
fun RoundSheet(
    o: RoundOptions,
    onTopic: (String) -> Unit,
    onDifficulty: (String) -> Unit,
    onAmount: (Int) -> Unit,
    onPlay: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val f = o.filters
    val look = Looks.of(f.category)
    Column(modifier.background(QP.c.bg)) {
        Box(Modifier.fillMaxWidth().background(look.ground).clipToBounds().heightIn(min = 112.dp)) {
            Art(look, 128.dp, Modifier.align(Alignment.TopEnd).offset(x = (-56).dp, y = 10.dp))
            Text(
                f.category, color = look.on, fontSize = 34.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 22.dp, top = 20.dp, end = 130.dp, bottom = 18.dp),
            )
            IconButton("Close", onClose, Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp)) { CrossIcon(look.on) }
        }
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (o.topics.size > 1) Group("Topic") {
                Pill("Everything", o.total, f.subcategory.isEmpty()) { onTopic("") }
                o.topics.forEach { (t, n) -> Pill(t, n, f.subcategory == t) { onTopic(t) } }
            }
            Group("Difficulty") {
                Config.DIFFICULTIES.forEach { (key, label) ->
                    val n = o.difficulties[key] ?: 0
                    Pill(label, n, f.difficulty == key, enabled = n > 0) { onDifficulty(key) }
                }
            }
            Group("Length") {
                o.lengths.forEach { n -> Pill("$n", null, o.playable == n) { onAmount(n) } }
                if (o.available <= RoundOptions.ALL_LIMIT) {
                    Pill("All ${o.available}", null, o.playable == o.available) { onAmount(RoundOptions.ALL) }
                }
            }
        }
        BigButton(
            "Play ${plural(o.playable)}", onPlay,
            Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 4.dp, bottom = 18.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(title: String, pills: @Composable () -> Unit) {
    Column {
        Text(title, color = QP.c.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { pills() }
    }
}

@Composable
private fun Pill(label: String, count: Int?, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val fg = if (selected) QP.c.bg else if (enabled) QP.c.ink else QP.c.soft
    Row(
        Modifier.clip(shape)
            .then(
                if (selected) Modifier.background(QP.c.ink)
                else if (enabled) Modifier.background(QP.c.fill) else Modifier.border(1.dp, QP.c.line, shape)
            )
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp).padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(label, color = fg, fontSize = 17.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        if (count != null) Text("$count", color = if (selected) fg else QP.c.soft, fontSize = 14.sp)
    }
}
