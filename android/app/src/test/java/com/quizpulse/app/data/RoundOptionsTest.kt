package com.quizpulse.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoundOptionsTest {
    private fun qs(cat: String, sub: String, diff: String, n: Int) =
        List(n) { Question(cat, sub, diff, "$cat $sub $diff $it", "a", listOf("b")) }

    private val pool = qs("Mythology", "Greek", "easy", 30) + qs("Mythology", "Celtic", "easy", 2) +
        qs("Mythology", "Celtic", "hard", 7) + qs("Science", "", "medium", 3)

    @Test fun countsWhatIsReallyAvailable() {
        val o = RoundOptions.of(pool, Filters(category = "Mythology", subcategory = "Celtic"))
        assertEquals(39, o.total)
        assertEquals(listOf("Greek" to 30, "Celtic" to 9), o.topics)
        assertEquals(mapOf("" to 9, "easy" to 2, "medium" to 0, "hard" to 7), o.difficulties)
        assertEquals(listOf(5), o.lengths)
        assertEquals(9, o.playable) // asked for 10
    }

    @Test fun dropsADifficultyWithNoQuestions() {
        val o = RoundOptions.of(pool, Filters(category = "Science", difficulty = "hard"))
        assertEquals("", o.filters.difficulty)
        assertEquals(3, o.playable)
    }

    @Test fun allNeverBecomesAHugeRound() {
        val all = Filters(amount = RoundOptions.ALL, category = "Mythology", subcategory = "Celtic")
        assertEquals(9, RoundOptions.of(pool, all).playable)
        assertEquals(10, RoundOptions.of(pool, all.copy(subcategory = "")).playable)
    }

    @Test fun bestScoreComparesAccuracyThenLength() {
        assertTrue(BestScore(1, 5).beats(null))
        assertTrue(BestScore(9, 10).beats(BestScore(4, 5)))
        assertTrue(BestScore(8, 10).beats(BestScore(4, 5)))
        assertFalse(BestScore(4, 5).beats(BestScore(8, 10)))
    }
}
