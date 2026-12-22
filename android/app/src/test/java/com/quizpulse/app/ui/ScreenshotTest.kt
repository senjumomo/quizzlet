package com.quizpulse.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.drawToBitmap
import com.quizpulse.app.Miss
import com.quizpulse.app.QuizState
import com.quizpulse.app.ResultState
import com.quizpulse.app.UiState
import com.quizpulse.app.data.BestScore
import com.quizpulse.app.data.Filters
import com.quizpulse.app.data.Question
import com.quizpulse.app.data.RoundOptions
import com.quizpulse.app.ui.theme.QuizPulseTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Renders each screen on the JVM and writes PNGs. Skipped unless -Dscreenshots.dir is set.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val outDir = System.getProperty("screenshots.dir").orEmpty()

    private fun shot(name: String, content: @Composable () -> Unit) {
        assumeTrue(outDir.isNotEmpty())
        rule.setContent { QuizPulseTheme(content) }
        rule.mainClock.advanceTimeBy(2_000)
        rule.waitForIdle()
        val bmp = rule.activity.window.decorView.drawToBitmap()
        File(outDir).mkdirs()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun q(category: String, sub: String, text: String, right: String, vararg wrong: String) =
        Question(category, sub, "easy", text, right, wrong.toList())

    private val thor = q("Mythology", "Norse", "What is the name of Thor's hammer in Norse mythology?", "Mjolnir", "Gungnir", "Gram", "Hrunting")
    private val questions = Looks.order.flatMap { c -> List(12 + c.length) { q(c, "", "$c $it", "a", "b") } } +
        listOf("Greek" to 24, "Norse" to 9, "Egyptian" to 7, "Roman" to 3).flatMap { (s, n) -> List(n) { q("Mythology", s, "$s $it", "a", "b") } }

    private fun home(state: UiState) = @Composable { HomeScreen(state, {}, {}, {}, {}, {}, {}) }
    private fun quiz(state: QuizState, leaving: Boolean = false) = @Composable { QuizScreen(state, true, leaving, {}, {}, {}, {}, {}, {}) }

    private val answered = QuizState(
        questions = List(10) { thor }, filters = null, index = 3,
        choices = listOf("Gungnir", "Mjolnir", "Gram", "Hrunting"),
        picks = listOf("Mjolnir", "Gram", "Mjolnir", "Gram"),
    )

    private val ready = UiState(
        questions = questions, bests = mapOf("Science" to BestScore(8, 10)),
        missed = setOf("Greek 1", "Greek 2", "Music 3"),
    )

    @Test fun home() = shot("1-home", home(ready))

    @Test @Config(qualifiers = "w800dp-h1280dp-xhdpi") fun homeTablet() = shot("1-home-tablet", home(ready))

    @Test @Config(qualifiers = "+night") fun homeDark() = shot("1-home-dark", home(ready))

    @Test fun homeOffline() = shot("1-home-offline", home(UiState(error = "Could not reach the question sheet. Check your connection.")))

    @Test fun round() = shot("2-round") {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
            RoundSheet(RoundOptions.of(questions, Filters(category = "Mythology", subcategory = "Egyptian")), {}, {}, {}, {}, {})
        }
    }

    @Test fun quizAnswered() = shot("3-quiz", quiz(answered))

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.3f) fun quizSmall() = shot("3-quiz-small", quiz(
        answered.copy(
            questions = List(10) { thor.copy(category = "Geography", question = "A deliberately long question that keeps going so that it has to scroll on a very small phone with large text turned on, and still leaves the answers in reach?") },
        ), leaving = true,
    ))

    @Test @Config(qualifiers = "w800dp-h360dp-land-xhdpi") fun quizLandscape() = shot("3-quiz-landscape", quiz(answered))

    @Test fun quizScenario() = shot("3-quiz-scenario", quiz(QuizState(
        questions = List(10) {
            q(SCENARIOS, "Your Dog", "Your dog is scratching at the back door to come in. Then you look down. He is asleep at your feet. What do you do?",
                "Keep the door shut", "Let it in before it wakes him", "Call his name through the door", "Step outside to check")
                .copy(explanation = "The real one is already inside. Whatever is out there learned his scratch.")
        },
        filters = null, choices = listOf("Let it in before it wakes him", "Keep the door shut", "Call his name through the door", "Step outside to check"),
        picks = listOf("Let it in before it wakes him"),
    )))

    @Test fun results() = shot("4-results") {
        ResultsScreen(
            ResultState(
                "Mythology", List(10) { it != 1 && it != 3 }, listOf(Miss(thor, "Gram"), Miss(thor.copy(question = "Which Egyptian goddess was the wife and sister of Osiris?", correctAnswer = "Isis"), "Hathor")),
                6, 74, "Your best Mythology round yet.", Filters(category = "Mythology"),
            ), {}, {}, {}, {},
        )
    }
}
