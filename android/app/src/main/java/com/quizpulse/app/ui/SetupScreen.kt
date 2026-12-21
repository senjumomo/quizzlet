package com.quizpulse.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.SheetStatus
import com.quizpulse.app.UiState
import com.quizpulse.app.data.Config
import com.quizpulse.app.ui.theme.QP

@Composable
fun SetupScreen(
    state: UiState,
    onAmount: (Int) -> Unit,
    onDifficulty: (String) -> Unit,
    onCategory: (String) -> Unit,
    onSubcategory: (String) -> Unit,
    onRetry: () -> Unit,
    onStart: () -> Unit,
) {
    val f = state.filters
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp)
        ) {
            // Editorial hero
            Text(
                text = buildAnnotatedString {
                    append("Test what you ")
                    withStyle(SpanStyle(color = QP.Accent, fontStyle = FontStyle.Italic)) {
                        append("know.")
                    }
                },
                color = QP.Ink,
                fontFamily = FontFamily.Serif,
                fontSize = 36.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.8).sp,
                lineHeight = 40.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "A curated round of trivia, served straight from your live Google Sheet.",
                color = QP.InkSecondary,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(10.dp))
            StatusLine(state.sheetStatus)
            Spacer(Modifier.height(20.dp))

            AnimatedVisibility(state.error != null, enter = fadeIn(), exit = fadeOut()) {
                ErrorBannerView(state.error?.message.orEmpty(), onRetry)
            }

            SectionLabel("Questions")
            SegmentedTrack(
                options = Config.AMOUNTS.map { it to it.toString() },
                selected = f.amount,
                onSelect = onAmount,
            )

            Spacer(Modifier.height(16.dp))
            SectionLabel("Difficulty")
            SegmentedTrack(options = Config.DIFFICULTIES, selected = f.difficulty, onSelect = onDifficulty)

            val badge = when (val s = state.sheetStatus) {
                SheetStatus.Syncing -> "Loading…"
                is SheetStatus.Ready -> "${s.totalQuestions} questions"
                SheetStatus.Offline -> "Unavailable"
            }
            Spacer(Modifier.height(18.dp))
            SectionLabel("Category", badge)
            val chips = listOf("" to "All Topics") + state.categories.keys.map { it to it }
            chips.chunked(2).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { (key, label) ->
                        CategoryChip(
                            catKey = key,
                            name = label,
                            active = f.category == key,
                            onClick = { onCategory(key) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            val subs = state.categories[f.category].orEmpty()
            AnimatedVisibility(f.category.isNotEmpty() && subs.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    SectionLabel("Subcategory")
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        SubcatPill("All", f.subcategory.isEmpty()) { onSubcategory("") }
                        subs.forEach { sub -> SubcatPill(sub, f.subcategory == sub) { onSubcategory(sub) } }
                    }
                }
            }
        }

        // Sticky CTA with soft fade into ivory background
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .bleedHorizontal(20.dp)
                .background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to QP.Bg, 1f to QP.Bg))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
        ) {
            PrimaryButton("Start Round", onStart)
        }
    }
}

@Composable
private fun StatusLine(status: SheetStatus) {
    val (text, dotColor) = when (status) {
        SheetStatus.Syncing -> "Syncing sheet…" to QP.BorderStrong
        is SheetStatus.Ready -> "Live sheet connected" to QP.Accent
        SheetStatus.Offline -> "Offline" to QP.Wrong
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.size(7.dp))
        Text(text, color = QP.InkTertiary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ErrorBannerView(message: String, onRetry: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(QP.RadiusControl)
            .background(QP.WrongBg)
            .border(1.dp, QP.WrongBorder, QP.RadiusControl)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(message, color = QP.Wrong, fontSize = 13.5.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .clip(QP.Pill)
                .border(1.dp, QP.Wrong, QP.Pill)
                .pressable(onClick = onRetry)
                .padding(horizontal = 13.dp, vertical = 6.dp)
        ) {
            Text("Retry", color = QP.Wrong, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        }
    }
}

@Composable
private fun SectionLabel(title: String, info: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title.uppercase(), color = QP.InkTertiary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.9.sp)
        if (info != null) Text(info, color = QP.InkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun <T> SegmentedTrack(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .paperCard(QP.RadiusControl, bg = QP.SurfaceMuted, border = QP.Border)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            val textColor by animateColorAsState(if (active) QP.Ink else QP.InkSecondary, label = "pillText")
            Box(
                Modifier
                    .weight(1f)
                    .then(if (active) Modifier.shadow(2.dp, QP.RadiusSm, ambientColor = QP.Ink.copy(alpha = 0.08f), spotColor = QP.Ink.copy(alpha = 0.1f)) else Modifier)
                    .clip(QP.RadiusSm)
                    .then(if (active) Modifier.background(QP.Surface) else Modifier)
                    .pressable(pressedScale = 0.96f, role = Role.RadioButton) { onSelect(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = textColor, fontSize = 13.5.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CategoryChip(catKey: String, name: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = QP.RadiusControl
    Row(
        modifier
            .heightIn(min = 48.dp)
            .paperCard(
                shape,
                bg = if (active) QP.AccentSoft else QP.Surface,
                border = if (active) QP.Accent else QP.Border,
            )
            .pressable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (active) QP.Accent else QP.SurfaceMuted),
            contentAlignment = Alignment.Center,
        ) { CategoryIcon(catKey, active = active) }
        Spacer(Modifier.size(9.dp))
        Text(
            name,
            color = if (active) QP.Accent else QP.Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun SubcatPill(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(QP.Pill)
            .background(if (active) QP.Ink else QP.Surface)
            .border(1.dp, if (active) QP.Ink else QP.Border, QP.Pill)
            .pressable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            color = if (active) Color(0xFFFFFEFC) else QP.InkSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
