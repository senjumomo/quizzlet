package com.quizpulse.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.QuizState
import com.quizpulse.app.ui.theme.QP

private fun diffDotColor(d: String) = when (d.lowercase()) {
    "easy" -> QP.DiffEasy
    "hard" -> QP.DiffHard
    else -> QP.DiffMed
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(quiz: QuizState, onChoose: (String) -> Unit, onNext: () -> Unit) {
    val q = quiz.current
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = if (quiz.answered) 96.dp else 16.dp)
        ) {
            // Top progress row
            Row(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Question ")
                        withStyle(SpanStyle(color = QP.Ink, fontWeight = FontWeight.Bold)) {
                            append("${quiz.index + 1}")
                        }
                        append(" of ${quiz.questions.size}")
                    },
                    color = QP.InkSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                StreakIndicator(quiz.streak, quiz.streakPops)
            }

            // Hairline progress bar
            val progress by animateFloatAsState(
                if (quiz.answered) (quiz.index + 1f) / quiz.questions.size else quiz.index.toFloat() / quiz.questions.size,
                tween(380, easing = FastOutSlowInEasing),
                label = "progress",
            )
            Box(Modifier.fillMaxWidth().height(3.dp).clip(QP.Pill).background(QP.Border)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).clip(QP.Pill).background(QP.Accent))
            }
            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = quiz.index,
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 32 }) togetherWith fadeOut(tween(120))
                },
                label = "question",
            ) { idx ->
                val shown = if (idx == quiz.index) quiz else null
                val curQ = quiz.questions[idx]
                Column {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .shadow(10.dp, QP.RadiusCard, ambientColor = QP.Ink.copy(alpha = 0.05f), spotColor = QP.Ink.copy(alpha = 0.08f))
                            .paperCard(QP.RadiusCard)
                            .padding(horizontal = 22.dp, vertical = 24.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(curQ.category.uppercase(), color = QP.InkTertiary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                            if (curQ.subcategory.isNotEmpty() && !curQ.subcategory.equals("general", true)) {
                                Text("·", color = QP.BorderStrong, fontSize = 12.sp)
                                Text(curQ.subcategory.uppercase(), color = QP.InkTertiary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                            }
                            Text("·", color = QP.BorderStrong, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(diffDotColor(curQ.difficulty)))
                                Spacer(Modifier.size(5.dp))
                                Text(
                                    curQ.difficulty.uppercase(),
                                    color = QP.InkSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp,
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            curQ.question,
                            color = QP.Ink,
                            fontFamily = FontFamily.Serif,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 30.sp,
                            letterSpacing = (-0.2).sp,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    if (shown != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            shown.choices.forEachIndexed { i, choice ->
                                val state = when {
                                    !shown.answered -> OptState.Idle
                                    choice == shown.current.correctAnswer -> OptState.Correct
                                    choice == shown.selected -> OptState.Wrong
                                    else -> OptState.Disabled
                                }
                                OptionCard(
                                    letter = ('A' + i).toString(),
                                    text = choice,
                                    state = state,
                                    onClick = { onChoose(choice) },
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = quiz.answered,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 4 },
            exit = fadeOut(tween(100)) + slideOutVertically { it / 4 },
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .bleedHorizontal(20.dp)
                    .background(Brush.verticalGradient(0f to Color.Transparent, 0.3f to QP.Bg, 1f to QP.Bg))
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp)
            ) {
                PrimaryButton(if (quiz.isLast) "View Results" else "Next Question", onNext)
            }
        }
    }
}

@Composable
private fun StreakIndicator(streak: Int, pops: Int) {
    val active = streak > 0
    val scale = remember { Animatable(1f) }
    LaunchedEffect(pops) {
        if (pops > 0) {
            scale.animateTo(1.12f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }
    Row(
        Modifier
            .scale(scale.value)
            .clip(QP.Pill)
            .background(if (active) QP.BrassSoft else Color.Transparent)
            .border(1.dp, if (active) QP.BrassBorder else Color.Transparent, QP.Pill)
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlameIcon(color = if (active) QP.Brass else QP.InkTertiary)
        Spacer(Modifier.size(4.dp))
        Text("$streak", color = if (active) QP.Brass else QP.InkTertiary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private enum class OptState { Idle, Correct, Wrong, Disabled }

@Composable
private fun OptionCard(letter: String, text: String, state: OptState, onClick: () -> Unit) {
    val shape = QP.RadiusControl
    val bg by animateColorAsState(
        when (state) {
            OptState.Correct -> QP.CorrectBg
            OptState.Wrong -> QP.WrongBg
            else -> QP.Surface
        }, label = "optBg",
    )
    val border by animateColorAsState(
        when (state) {
            OptState.Correct -> QP.CorrectBorder
            OptState.Wrong -> QP.WrongBorder
            else -> QP.Border
        }, label = "optBorder",
    )
    val badgeBg by animateColorAsState(
        when (state) {
            OptState.Correct -> QP.Correct
            OptState.Wrong -> QP.Wrong
            else -> QP.SurfaceMuted
        }, label = "badgeBg",
    )
    val textColor by animateColorAsState(
        when (state) {
            OptState.Correct -> QP.Correct
            OptState.Wrong -> QP.Wrong
            else -> QP.Ink
        }, label = "optText",
    )

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state) {
        if (state == OptState.Wrong) {
            shake.animateTo(0f, keyframes {
                durationMillis = 320
                -2f at 48; 3f at 96; -3f at 160; 3f at 224; -2f at 272; 0f at 320
            })
        }
    }

    Row(
        Modifier
            .fillMaxWidth()
            .offset { IntOffset((shake.value * density).toInt(), 0) }
            .alpha(if (state == OptState.Disabled) 0.52f else 1f)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .pressable(enabled = state == OptState.Idle, pressedScale = 0.99f, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(badgeBg)
                .border(1.dp, if (state == OptState.Correct || state == OptState.Wrong) Color.Transparent else QP.Border, RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                letter,
                color = if (state == OptState.Correct || state == OptState.Wrong) Color(0xFFFFFEFC) else QP.InkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.size(13.dp))
        Text(text, color = textColor, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp, modifier = Modifier.weight(1f))
        if (state == OptState.Correct) {
            Spacer(Modifier.size(8.dp))
            CheckIcon()
        } else if (state == OptState.Wrong) {
            Spacer(Modifier.size(8.dp))
            CrossIcon()
        }
    }
}
