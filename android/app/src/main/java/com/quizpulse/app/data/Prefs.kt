package com.quizpulse.app.data

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("quizpulse", Context.MODE_PRIVATE)

    /** Last used round length and difficulty. */
    fun loadFilters(): Filters = Filters(
        amount = sp.getInt("amount", 10).takeIf { it in listOf(5, 10, 20, RoundOptions.ALL) } ?: 10,
        difficulty = sp.getString("diff", "")?.takeIf { d -> Config.DIFFICULTIES.any { it.first == d } } ?: "",
    )

    fun saveFilters(f: Filters) {
        sp.edit().putInt("amount", f.amount).putString("diff", f.difficulty).apply()
    }

    var soundEnabled: Boolean
        get() = sp.getBoolean("sound", true)
        set(v) { sp.edit().putBoolean("sound", v).apply() }

    /** Best round per category. */
    fun loadBests(): Map<String, BestScore> = sp.all.mapNotNull { (k, v) ->
        if (!k.startsWith(BEST)) return@mapNotNull null
        val parts = (v as? String)?.split('/')?.mapNotNull { it.toIntOrNull() }
        if (parts?.size == 2 && parts[1] > 0) k.removePrefix(BEST) to BestScore(parts[0], parts[1]) else null
    }.toMap()

    fun saveBest(category: String, best: BestScore) {
        sp.edit().putString(BEST + category, "${best.score}/${best.total}").apply()
    }

    /** Text of every question answered wrong and not yet put right. */
    var missed: Set<String>
        get() = sp.getStringSet("missed", emptySet()).orEmpty().toSet()
        set(v) { sp.edit().putStringSet("missed", v).apply() }

    private companion object {
        const val BEST = "best:"
    }
}
