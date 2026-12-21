package com.quizpulse.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizpulse.app.data.Config
import com.quizpulse.app.ui.BackChevronIcon
import com.quizpulse.app.ui.BrandClockIcon
import com.quizpulse.app.ui.ConfettiBurst
import com.quizpulse.app.ui.GlowBackground
import com.quizpulse.app.ui.LoadingScreen
import com.quizpulse.app.ui.QuizScreen
import com.quizpulse.app.ui.ResultsScreen
import com.quizpulse.app.ui.SetupScreen
import com.quizpulse.app.ui.SheetIcon
import com.quizpulse.app.ui.SoundIcon
import com.quizpulse.app.ui.pressable
import com.quizpulse.app.ui.theme.QP
import com.quizpulse.app.ui.theme.QuizPulseTheme

class MainActivity : ComponentActivity() {
    private val vm: QuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bar = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
        enableEdgeToEdge(statusBarStyle = bar, navigationBarStyle = bar)
        setContent {
            QuizPulseTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                App(
                    state = state,
                    vm = vm,
                    openSheet = { openUrl(Config.SHEET_URL) },
                    share = { share(vm.shareText()) },
                )
            }
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
        }
    }

    private fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "QuizPulse — Trivia Challenge")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(send, "Share Result"))
    }
}

@Composable
private fun App(state: UiState, vm: QuizViewModel, openSheet: () -> Unit, share: () -> Unit) {
    var confirmQuit by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = state.screen != Screen.Setup) {
        when (state.screen) {
            Screen.Quiz -> confirmQuit = true
            else -> vm.backToSetup()
        }
    }

    GlowBackground {
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Header(
                    inQuiz = state.screen == Screen.Quiz,
                    soundOn = state.soundOn,
                    onExitQuiz = { confirmQuit = true },
                    onToggleSound = vm::toggleSound,
                    onOpenSheet = openSheet,
                    onHome = {
                        if (state.screen == Screen.Quiz) confirmQuit = true
                        else if (state.screen != Screen.Setup) vm.backToSetup()
                    },
                )
                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = {
                        (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 40 }) togetherWith fadeOut(tween(140))
                    },
                    label = "screen",
                ) { screen ->
                    when (screen) {
                        Screen.Setup -> SetupScreen(
                            state = state,
                            onAmount = vm::setAmount,
                            onDifficulty = vm::setDifficulty,
                            onCategory = vm::setCategory,
                            onSubcategory = vm::setSubcategory,
                            onRetry = vm::retry,
                            onStart = vm::startQuiz,
                        )
                        Screen.Loading -> LoadingScreen()
                        Screen.Quiz -> state.quiz?.let { QuizScreen(it, vm::choose, vm::next) } ?: Box(Modifier.fillMaxSize())
                        Screen.Results -> state.result?.let { ResultsScreen(it, vm::backToSetup, share) } ?: Box(Modifier.fillMaxSize())
                    }
                }
            }
        }

        val result = state.result
        if (state.screen == Screen.Results && result != null && result.celebrate) {
            ConfettiBurst(trigger = result)
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            containerColor = QP.Surface,
            titleContentColor = QP.Ink,
            title = { Text("Leave this round?", fontFamily = FontFamily.Serif, fontSize = 22.sp) },
            text = { Text("Your progress in this round will be lost.", color = QP.InkSecondary, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { confirmQuit = false; vm.backToSetup() }) {
                    Text("Leave", color = QP.Wrong, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmQuit = false }) {
                    Text("Stay", color = QP.Ink, fontWeight = FontWeight.Medium)
                }
            },
        )
    }
}

@Composable
private fun Header(
    inQuiz: Boolean,
    soundOn: Boolean,
    onExitQuiz: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenSheet: () -> Unit,
    onHome: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier.weight(1f).pressable(pressedScale = 0.98f, onClick = onHome),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(QP.Accent),
                    contentAlignment = Alignment.Center,
                ) { BrandClockIcon() }
                Spacer(Modifier.size(10.dp))
                Text(
                    "QuizPulse",
                    color = QP.Ink,
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.4).sp,
                )
            }
            if (inQuiz) {
                HeaderIconButton(description = "Leave round", onClick = onExitQuiz) {
                    BackChevronIcon(color = QP.InkSecondary)
                }
                Spacer(Modifier.size(4.dp))
            }
            HeaderIconButton(description = "Open Google Sheet database", onClick = onOpenSheet) {
                SheetIcon(color = QP.InkSecondary)
            }
            Spacer(Modifier.size(4.dp))
            HeaderIconButton(
                description = if (soundOn) "Mute sound effects" else "Unmute sound effects",
                onClick = onToggleSound,
            ) { SoundIcon(on = soundOn, color = QP.InkSecondary) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(QP.Border))
    }
}

@Composable
private fun HeaderIconButton(description: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .pressable(pressedScale = 0.92f, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { icon() }
}
