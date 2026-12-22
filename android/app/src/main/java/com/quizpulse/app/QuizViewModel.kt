package com.quizpulse.app

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quizpulse.app.data.BestScore
import com.quizpulse.app.data.Config
import com.quizpulse.app.data.Filters
import com.quizpulse.app.data.Prefs
import com.quizpulse.app.data.Question
import com.quizpulse.app.data.QuestionPicker
import com.quizpulse.app.data.RoundOptions
import com.quizpulse.app.data.SheetRepository
import com.quizpulse.app.fx.Haptic
import com.quizpulse.app.fx.Haptics
import com.quizpulse.app.fx.SoundEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class Screen { Home, Quiz, Results }

data class QuizState(
    val questions: List<Question>,
    /** What was chosen on the round sheet, or null for a mixed or replay round. */
    val filters: Filters?,
    val choices: List<String>,
    /** The answer picked for each question so far. */
    val picks: List<String> = emptyList(),
    val index: Int = 0,
    val startedAt: Long = 0,
) {
    val current: Question get() = questions[index]
    val answered: Boolean get() = picks.size > index
    val isLast: Boolean get() = index + 1 >= questions.size
    val marks: List<Boolean> get() = picks.mapIndexed { i, p -> p == questions[i].correctAnswer }
    val streak: Int get() = marks.takeLastWhile { it }.size
}

data class Miss(val question: Question, val picked: String)

data class ResultState(
    val category: String,
    val marks: List<Boolean>,
    val missed: List<Miss>,
    val bestStreak: Int,
    val seconds: Int,
    val message: String,
    val filters: Filters?,
) {
    val score: Int get() = marks.count { it }
    val total: Int get() = marks.size
    val celebrate: Boolean get() = score * 5 >= total * 4
}

data class UiState(
    val screen: Screen = Screen.Home,
    val soundOn: Boolean = true,
    val questions: List<Question> = emptyList(),
    val error: String? = null,
    val bests: Map<String, BestScore> = emptyMap(),
    val missed: Set<String> = emptySet(),
    /** Non-null while the round sheet is open. */
    val round: RoundOptions? = null,
    val quiz: QuizState? = null,
    val result: ResultState? = null,
) {
    val missedCount: Int get() = questions.count { it.question in missed }
}

class QuizViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)
    private val repo = SheetRepository()
    private val sound = SoundEngine()
    private val haptics = Haptics(app)

    private val _state = MutableStateFlow(
        UiState(soundOn = prefs.soundEnabled, bests = prefs.loadBests(), missed = prefs.missed)
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        sound.enabled = _state.value.soundOn
        load()
    }

    private fun tap() = haptics.trigger(Haptic.Tap)

    fun toggleSound() {
        val on = !_state.value.soundOn
        sound.enabled = on
        prefs.soundEnabled = on
        _state.update { it.copy(soundOn = on) }
        tap()
    }

    fun load() {
        _state.update { it.copy(error = null) }
        viewModelScope.launch {
            try {
                val data = repo.load()
                _state.update { it.copy(questions = data.questions) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Could not load the question sheet.") }
            }
        }
    }

    // ---- Choosing a round ----

    fun openCategory(category: String) {
        tap()
        setRound(prefs.loadFilters().copy(category = category))
    }

    fun setTopic(t: String) = editRound { it.copy(subcategory = t) }
    fun setDifficulty(d: String) = editRound { it.copy(difficulty = d) }
    fun setAmount(n: Int) = editRound { it.copy(amount = n) }
    fun closeRound() = _state.update { it.copy(round = null) }

    private fun editRound(change: (Filters) -> Filters) {
        val r = _state.value.round ?: return
        tap()
        setRound(change(r.filters))
    }

    private fun setRound(f: Filters) = _state.update { it.copy(round = RoundOptions.of(it.questions, f)) }

    fun playRound() {
        val f = _state.value.round?.filters ?: return
        prefs.saveFilters(f)
        start(QuestionPicker.filter(_state.value.questions, f), f.amount, f)
    }

    fun playMix() = start(_state.value.questions, Config.MIX_SIZE, null)

    fun playMissed() = _state.value.let { s ->
        start(s.questions.filter { it.question in s.missed }, Config.MIX_SIZE, null)
    }

    fun replayMissed() {
        val missed = _state.value.result?.missed ?: return
        start(missed.map { it.question }, missed.size, null)
    }

    fun newRound() {
        val f = _state.value.result?.filters ?: return playMix()
        start(QuestionPicker.filter(_state.value.questions, f), f.amount, f)
    }

    private fun start(pool: List<Question>, amount: Int, filters: Filters?) {
        val picked = pool.shuffled().take(amount)
        if (picked.isEmpty()) return
        tap()
        _state.update {
            it.copy(
                screen = Screen.Quiz,
                round = null,
                quiz = QuizState(picked, filters, choices(picked[0]), startedAt = SystemClock.elapsedRealtime()),
            )
        }
    }

    private fun choices(q: Question) = (q.incorrectAnswers + q.correctAnswer).shuffled()

    // ---- Playing ----

    fun choose(choice: String) {
        val q = _state.value.quiz ?: return
        if (q.answered) return
        val correct = choice == q.current.correctAnswer
        val missed = _state.value.missed.let { if (correct) it - q.current.question else it + q.current.question }
        prefs.missed = missed
        _state.update { it.copy(quiz = q.copy(picks = q.picks + choice), missed = missed) }
        if (correct) {
            sound.playCorrect(); haptics.trigger(Haptic.Correct)
        } else {
            sound.playWrong(); haptics.trigger(Haptic.Wrong)
        }
    }

    fun next() {
        val q = _state.value.quiz ?: return
        if (!q.answered) return
        tap()
        if (q.isLast) return finish(q)
        val i = q.index + 1
        _state.update { it.copy(quiz = q.copy(index = i, choices = choices(q.questions[i]))) }
    }

    private fun finish(q: QuizState) {
        val marks = q.marks
        val score = BestScore(marks.count { it }, marks.size)
        val category = q.filters?.category
        val old = category?.let { _state.value.bests[it] }
        val isBest = category != null && score.beats(old)
        if (isBest) prefs.saveBest(category!!, score)

        var run = 0
        val bestStreak = marks.maxOf { ok -> run = if (ok) run + 1 else 0; run }
        val share = score.score.toDouble() / score.total
        val result = ResultState(
            category = category ?: q.current.category,
            marks = marks,
            missed = q.questions.zip(q.picks) { question, pick -> Miss(question, pick) }
                .filter { it.picked != it.question.correctAnswer },
            bestStreak = bestStreak,
            seconds = ((SystemClock.elapsedRealtime() - q.startedAt) / 1000.0).roundToInt().coerceAtLeast(1),
            message = when {
                isBest && old != null && share > old.score.toDouble() / old.total -> "Your best $category round yet."
                share == 1.0 -> "A clean sweep."
                share >= .7 -> "Strong round."
                share >= .4 -> "Plenty to build on."
                else -> "Tough one. Have a look at the answers."
            },
            filters = q.filters,
        )
        _state.update {
            it.copy(
                screen = Screen.Results,
                result = result,
                bests = if (isBest) it.bests + (category!! to score) else it.bests,
            )
        }
        if (result.celebrate) {
            sound.playFinish(); haptics.trigger(Haptic.Finish)
        }
    }

    fun goHome() {
        tap()
        _state.update { it.copy(screen = Screen.Home) }
    }

    fun shareText(): String {
        val r = _state.value.result ?: return ""
        val topic = r.filters?.let { " (${it.category})" }.orEmpty()
        return "I got ${r.score} of ${r.total} on QuizPulse$topic. Can you beat it? ${Config.WEB_URL}"
    }
}
