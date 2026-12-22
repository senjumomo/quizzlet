package com.quizpulse.app.data

data class Question(
    val category: String,
    val subcategory: String,
    val difficulty: String,
    val question: String,
    val correctAnswer: String,
    val incorrectAnswers: List<String>,
    /** Optional note shown once the question is answered. */
    val explanation: String = "",
)

data class SheetData(
    val questions: List<Question>,
    /** Number of rows that have a category. */
    val totalRows: Int,
    /** Category -> sorted subcategories (excluding "General"). */
    val categories: Map<String, List<String>>,
)

data class Filters(
    val amount: Int = 10,
    val difficulty: String = "",
    val category: String = "",
    val subcategory: String = "",
)

data class BestScore(val score: Int, val total: Int) {
    /** Higher accuracy wins; a longer round breaks ties. */
    fun beats(other: BestScore?): Boolean {
        if (other == null) return true
        val a = score * other.total
        val b = other.score * total
        return a > b || (a == b && total > other.total)
    }
}

object Config {
    const val SPREADSHEET_ID = "1o3kNHih-35T5-ssvNaJ9i4TAs38zSQHKyhBqTZ9AYX4"
    const val SHEET_URL = "https://docs.google.com/spreadsheets/d/$SPREADSHEET_ID/edit"
    const val WEB_URL = "https://senjumomo.github.io/quizzlet/"
    const val MIX_SIZE = 10
    val DIFFICULTIES = listOf("" to "Any", "easy" to "Easy", "medium" to "Medium", "hard" to "Hard")
}
