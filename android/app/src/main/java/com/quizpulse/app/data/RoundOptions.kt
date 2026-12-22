package com.quizpulse.app.data

/**
 * What the round sheet can offer for a category, counted from the real questions,
 * so it never offers a round that can't be played. Mirrors sheet() in the web app.
 */
data class RoundOptions(
    /** The requested filters, corrected to something playable. */
    val filters: Filters,
    val total: Int,
    /** Subcategory -> question count, largest first. */
    val topics: List<Pair<String, Int>>,
    /** Difficulty key ("" = any) -> question count within the chosen topic. */
    val difficulties: Map<String, Int>,
    val lengths: List<Int>,
    /** Questions matching [filters]. */
    val available: Int,
) {
    /** How many questions the round will really have. */
    val playable: Int get() = minOf(filters.amount, available)

    companion object {
        /** "All of them", offered only when that is [ALL_LIMIT] or fewer. */
        const val ALL = 99
        const val ALL_LIMIT = 20

        fun of(questions: List<Question>, wanted: Filters): RoundOptions {
            val inCategory = QuestionPicker.filter(questions, Filters(category = wanted.category))
            val inTopic = QuestionPicker.filter(inCategory, Filters(subcategory = wanted.subcategory))
            val counts = Config.DIFFICULTIES.associate { (key, _) ->
                key to if (key.isEmpty()) inTopic.size else inTopic.count { it.difficulty == key }
            }
            val difficulty = wanted.difficulty.takeIf { (counts[it] ?: 0) > 0 }.orEmpty()
            val available = counts.getValue(difficulty)
            val amount = if (wanted.amount == ALL && available > ALL_LIMIT) 10 else wanted.amount
            return RoundOptions(
                filters = wanted.copy(difficulty = difficulty, amount = amount),
                total = inCategory.size,
                topics = inCategory.map { it.subcategory }
                    .filter { it.isNotEmpty() && !it.equals("general", ignoreCase = true) }
                    .groupingBy { it }.eachCount().toList().sortedByDescending { it.second },
                difficulties = counts,
                lengths = listOf(5, 10, 20).filter { it < available },
                available = available,
            )
        }
    }
}
