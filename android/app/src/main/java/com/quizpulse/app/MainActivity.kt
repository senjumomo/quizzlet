package com.quizpulse.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quizpulse.app.data.Config
import com.quizpulse.app.ui.ConfettiBurst
import com.quizpulse.app.ui.HomeScreen
import com.quizpulse.app.ui.Looks
import com.quizpulse.app.ui.QuizScreen
import com.quizpulse.app.ui.ResultsScreen
import com.quizpulse.app.ui.RoundSheet
import com.quizpulse.app.ui.theme.QP
import com.quizpulse.app.ui.theme.QuizPulseTheme

class MainActivity : ComponentActivity() {
    private val vm: QuizViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizPulseTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                SystemBarIcons(state)
                App(state, vm, openSheet = { openUrl(Config.SHEET_URL) }, share = { share(vm.shareText()) })
            }
        }
    }

    /** Status and navigation icons must read on whatever colour the screen puts behind them. */
    @Composable
    private fun SystemBarIcons(state: UiState) {
        val dark = isSystemInDarkTheme()
        SideEffect {
            val bars = WindowCompat.getInsetsController(window, window.decorView)
            val quiz = state.quiz?.let { Looks.of(it.current.category).dark }
            val result = state.result?.let { Looks.of(it.category).dark }
            bars.isAppearanceLightStatusBars = !when (state.screen) {
                Screen.Quiz -> quiz ?: dark
                Screen.Results -> result ?: dark
                Screen.Home -> dark
            }
            bars.isAppearanceLightNavigationBars = !(if (state.screen == Screen.Quiz) quiz ?: dark else dark)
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
            putExtra(Intent.EXTRA_SUBJECT, "QuizPulse")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(send, "Share result"))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App(state: UiState, vm: QuizViewModel, openSheet: () -> Unit, share: () -> Unit) {
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val leave = { confirmLeave = false; vm.goHome() }
    val askToLeave = { if (state.quiz?.picks.isNullOrEmpty()) leave() else confirmLeave = true }

    BackHandler(enabled = state.screen != Screen.Home) {
        if (state.screen == Screen.Quiz && !confirmLeave) askToLeave() else leave()
    }

    Box(Modifier.fillMaxSize().background(QP.c.bg)) {
        AnimatedContent(
            state.screen,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
            label = "screen",
        ) { screen ->
            when (screen) {
                Screen.Home -> HomeScreen(
                    state, vm::playMix, vm::playMissed, vm::openCategory, vm::load, vm::toggleSound, openSheet,
                )
                Screen.Quiz -> state.quiz?.let {
                    QuizScreen(
                        it, state.soundOn, confirmLeave,
                        onChoose = vm::choose, onNext = { confirmLeave = false; vm.next() }, onQuit = askToLeave,
                        onStay = { confirmLeave = false }, onLeave = leave, onToggleSound = vm::toggleSound,
                    )
                }
                Screen.Results -> state.result?.let { ResultsScreen(it, vm::replayMissed, vm::newRound, share, vm::goHome) }
            }
        }
        val result = state.result
        if (state.screen == Screen.Results && result != null && result.celebrate) ConfettiBurst(trigger = result)
    }

    state.round?.let { options ->
        ModalBottomSheet(
            onDismissRequest = vm::closeRound,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            containerColor = QP.c.bg,
            dragHandle = null,
        ) {
            RoundSheet(options, vm::setTopic, vm::setDifficulty, vm::setAmount, vm::playRound, vm::closeRound)
        }
    }
}
