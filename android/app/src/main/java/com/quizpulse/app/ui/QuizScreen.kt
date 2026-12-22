package com.quizpulse.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizpulse.app.QuizState
import com.quizpulse.app.data.Question
import com.quizpulse.app.ui.theme.QP

@Composable
fun QuizScreen(
    quiz: QuizState,
    soundOn: Boolean,
    confirmLeave: Boolean,
    onChoose: (String) -> Unit,
    onNext: () -> Unit,
    onQuit: () -> Unit,
    onStay: () -> Unit,
    onLeave: () -> Unit,
    onToggleSound: () -> Unit,
) {
    val look = Looks.of(quiz.current.category)
    val ground by animateColorAsState(look.ground, tween(300), label = "ground")

    Box(Modifier.fillMaxSize().background(ground).clipToBounds()) {
        Art(look, 330.dp, Modifier.align(Alignment.TopEnd).offset(x = 70.dp, y = 150.dp), alpha = .2f)
        Column(
            Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 640.dp).fillMaxSize().padding(horizontal = 18.dp).padding(bottom = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton("Leave round", onQuit, Modifier.offset(x = (-12).dp)) { CrossIcon(look.on) }
                Progress(quiz, look.on, Modifier.weight(1f))
                Text("${quiz.index + 1}/${quiz.questions.size}", color = look.on, fontSize = 17.sp, modifier = Modifier.padding(start = 10.dp))
                IconButton(if (soundOn) "Mute sound" else "Turn sound on", onToggleSound, Modifier.offset(x = 12.dp)) {
                    SoundIcon(soundOn, look.on)
                }
            }
            if (confirmLeave) LeaveBar(onStay, onLeave)

            BoxWithConstraints(Modifier.weight(1f)) {
                val twoColumns = maxWidth >= 560.dp
                if (maxHeight / LocalDensity.current.fontScale < 460.dp) {
                    // Landscape, small phones or large text: question and answers scroll together.
                    key(quiz.index) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Prompt(quiz.current, quiz.answered, Modifier.padding(vertical = 12.dp))
                            Answers(quiz, twoColumns, onChoose)
                        }
                    }
                } else Column {
                    AnimatedContent(
                        quiz.index,
                        modifier = Modifier.weight(1f),
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 14 }) togetherWith fadeOut(tween(90))
                        },
                        label = "question",
                    ) { i ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                            Prompt(quiz.questions[i], i < quiz.picks.size, Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp))
                        }
                    }
                    Answers(quiz, twoColumns, onChoose)
                }
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 74.dp).padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (quiz.answered) {
                    val right = quiz.marks.last()
                    Text(
                        when {
                            right && quiz.streak > 2 -> "${quiz.streak} in a row!"
                            quiz.current.category == SCENARIOS -> if (right) "You made it." else "It got you."
                            else -> if (right) "Correct!" else "Not this time"
                        },
                        color = look.on, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    BigButton(if (quiz.isLast) "See results" else "Next", onNext, Modifier.widthIn(min = 148.dp), bg = look.on, fg = look.ground)
                }
            }
        }
    }
}

@Composable
private fun Prompt(q: Question, answered: Boolean, modifier: Modifier) {
    val look = Looks.of(q.category)
    val sub = q.subcategory.takeUnless { it.equals("general", ignoreCase = true) }.orEmpty()
    val long = q.question.length > 90
    Column(modifier.fillMaxWidth()) {
        Text(
            listOf(q.category, sub, q.difficulty.replaceFirstChar { it.uppercase() }).filter { it.isNotEmpty() }.joinToString(", "),
            color = look.on, fontSize = 16.sp,
        )
        Text(
            q.question, color = look.on, fontWeight = FontWeight.ExtraBold,
            fontSize = if (long) 24.sp else 30.sp, lineHeight = if (long) 28.sp else 34.sp,
            modifier = Modifier.padding(top = 10.dp).semantics { heading() },
        )
        if (answered && q.explanation.isNotEmpty()) Text(
            q.explanation, color = look.on, fontSize = 18.sp, lineHeight = 25.sp,
            modifier = Modifier.padding(top = 14.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun Answers(quiz: QuizState, twoColumns: Boolean, onChoose: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        quiz.choices.chunked(if (twoColumns) 2 else 1).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { c -> Answer(c, quiz, Modifier.weight(1f)) { onChoose(c) } }
            }
        }
    }
}

@Composable
private fun Progress(quiz: QuizState, color: Color, modifier: Modifier) {
    val marks = quiz.marks
    Row(
        modifier.clearAndSetSemantics { contentDescription = "Question ${quiz.index + 1} of ${quiz.questions.size}" },
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        quiz.questions.indices.forEach { i ->
            if (marks.getOrNull(i) == false) Box(Modifier.weight(1f).height(3.dp).background(color))
            else Mark(
                right = marks.getOrNull(i) == true, color = color, modifier = Modifier.weight(1f).height(12.dp),
                alpha = if (i <= quiz.index) 1f else .45f,
            )
        }
    }
}

@Composable
private fun LeaveBar(onStay: () -> Unit, onLeave: () -> Unit) {
    Row(
        Modifier.padding(top = 8.dp).fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Leave this round?", Modifier.weight(1f), color = InkFixed, fontSize = 17.sp)
        for ((label, action) in listOf("Stay" to onStay, "Leave" to onLeave)) {
            val leave = label == "Leave"
            Box(
                Modifier.pressable(onClick = action)
                    .background(if (leave) InkFixed else Color.Transparent, RoundedCornerShape(10.dp))
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text(label, color = if (leave) Color.White else InkFixed, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Answer(choice: String, quiz: QuizState, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val right = quiz.answered && choice == quiz.current.correctAnswer
    val wrong = quiz.answered && !right && choice == quiz.picks.last()
    val bg = when {
        right -> QP.Right
        wrong -> QP.Wrong
        quiz.answered -> Color.White.copy(alpha = .72f)
        else -> Color.White
    }
    val fg = if (right || wrong) Color.White else InkFixed
    Row(
        modifier.clip(shape).background(bg)
            .then(if (right || wrong) Modifier.border(3.dp, Color.White, shape) else Modifier)
            .clickable(enabled = !quiz.answered, role = Role.Button, onClick = onClick)
            .semantics { if (right) stateDescription = "Right answer" else if (wrong) stateDescription = "Your answer, wrong" }
            .heightIn(min = 58.dp).padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(choice, Modifier.weight(1f), color = fg, fontSize = 18.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        if (right) CheckIcon(fg) else if (wrong) CrossIcon(fg)
    }
}
