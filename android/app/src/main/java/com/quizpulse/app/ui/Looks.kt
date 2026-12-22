package com.quizpulse.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** A category's colour and illustration. Keep in step with the `T` table in the web app's index.html. */
class Look(ground: Long, val dark: Boolean, val art: ImageVector) {
    val ground = Color(ground)
    /** Text colour that reads on [ground]. */
    val on = if (dark) Color.White else InkFixed
}

val InkFixed = Color(0xFF1B1622)

private typealias Shape = ImageVector.Builder.() -> Unit

private fun fill(d: String, color: Long, alpha: Float = 1f): Shape = {
    addPath(addPathNodes(d), fill = SolidColor(Color(color)), fillAlpha = alpha)
}

private fun line(d: String, color: Long, width: Float, round: Boolean = false): Shape = {
    addPath(
        addPathNodes(d), stroke = SolidColor(Color(color)), strokeLineWidth = width,
        strokeLineCap = if (round) StrokeCap.Round else StrokeCap.Butt,
    )
}

private fun art(vararg shapes: Shape): ImageVector =
    ImageVector.Builder(defaultWidth = 100.dp, defaultHeight = 100.dp, viewportWidth = 100f, viewportHeight = 100f)
        .apply { shapes.forEach { it() } }
        .build()

/** Scenario category: gets a full-width tile and its own verdicts. */
const val SCENARIOS = "Something Is Off"

object Looks {
    /** Board order; categories the sheet adds later follow alphabetically with [fallback]. */
    val order = listOf(
        SCENARIOS, "Mythology", "Geography", "Music", "Science", "Sports", "Entertainment", "Space", "Literature",
        "Animals", "Video Games", "Food & Drink", "Series", "Cryptids", "General Knowledge", "History",
    )

    fun of(category: String): Look = all[category] ?: fallback

    private val fallback = Look(0xFF4A4358, dark = true, art(
            line("M30 34c0-28 42-28 42 0 0 18-21 18-21 36", 0xFFFFD23F, 14f, round = true),
            fill("M42 90a9 9 0 1 0 18 0a9 9 0 1 0 -18 0z", 0xFFFFD23F),
        ))

    private val all = mapOf(
        SCENARIOS to Look(0xFF0D1830, dark = true, art(
            fill("M10 46a42 42 0 1 0 84 0a42 42 0 1 0 -84 0z", 0xFFE9E3C4),
            fill("M28 26a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", 0xFFD3CBA4),
            fill("M71 58a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFD3CBA4),
            fill("M18 100 28 58 22 20 42 38h20l20-18-6 38 10 42z", 0xFF05070D),
            fill("M36 54a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFF3B30),
            fill("M58 54a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFF3B30),
            fill("M39.4 54a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z", 0xFFFFFFFF),
            fill("M61.4 54a1.6 1.6 0 1 0 3.2 0a1.6 1.6 0 1 0 -3.2 0z", 0xFFFFFFFF),
            line("M33 72l5 7 5-7 5 7 5-7 5 7 5-7 5 7 4-7", 0xFFFFFFFF, 2.5f),
        )),
        "Mythology" to Look(0xFF5A34C8, dark = true, art(
            fill("M50 4 22 50h20L32 98l46-58H56L70 4z", 0xFFFFD23F),
            fill("M70 4 56 40h22L32 98l22-50H36z", 0xFFF2A900),
        )),
        "Space" to Look(0xFF2A1458, dark = true, art(
            fill("M14 48a36 36 0 1 0 72 0a36 36 0 1 0 -72 0z", 0xFFFF7A2F),
            fill("M20 48a30 30 0 1 0 60 0a30 30 0 1 0 -60 0z", 0xFFFFC45C),
            fill("M25 48a25 25 0 1 0 50 0a25 25 0 1 0 -50 0z", 0xFF000000),
            fill("M0 56C20 43 80 43 100 56C80 70 20 70 0 56z", 0xFFFF9A3D),
            fill("M12 56C30 50 70 50 88 56C70 62 30 62 12 56z", 0xFFFFF1C9),
            fill("M7.5 18a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0z", 0xFFFFFFFF),
            fill("M88 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", 0xFFFFFFFF),
            fill("M14 88a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z", 0xFFFFFFFF),
        )),
        "Science" to Look(0xFF00736E, dark = true, art(
            fill("M38 8h24v28l26 46a10 10 0 0 1-9 15H21a10 10 0 0 1-9-15l26-46z", 0xFFC9F5EE),
            fill("M27 57h46l14 25a10 10 0 0 1-9 14H22a10 10 0 0 1-9-14z", 0xFFFF6FA3),
            fill("M36 74a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", 0xFFFFD0E1),
            fill("M56 84a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", 0xFFFFD0E1),
            fill("M37 4h26a4 4 0 0 1 4 4v1a4 4 0 0 1 -4 4h-26a4 4 0 0 1 -4 -4v-1a4 4 0 0 1 4 -4z", 0xFFFFFFFF),
        )),
        "History" to Look(0xFFB03F22, dark = true, art(
            fill("M50 6 96 32H4z", 0xFFFFE2C4),
            fill("M50 6 96 32H50z", 0xFFF3BD8E),
            fill("M12 36h14v46H12zM43 36h14v46H43zM74 36h14v46H74z", 0xFFFFE2C4),
            fill("M20 36h6v46h-6zM51 36h6v46h-6zM82 36h6v46h-6z", 0xFFF3BD8E),
            fill("M4 84h92v12H4z", 0xFFFFE2C4),
        )),
        "General Knowledge" to Look(0xFFFFC928, dark = false, art(
            fill("M50 4a34 34 0 0 1 18 63v9H32v-9A34 34 0 0 1 50 4z", 0xFFFFFFFF),
            fill("M50 4a34 34 0 0 1 18 63v9H54c20-20 20-52-4-72z", 0xFFFFE9A6),
            line("M40 74V48l10 8 10-8v26", 0xFFE2571E, 5f),
            fill("M33 79h34v8H33zM39 90h22v7H39z", 0xFF1B1622),
        )),
        "Entertainment" to Look(0xFFCC1A49, dark = true, art(
            fill("M20 42h60l-8 56H28z", 0xFFFFFFFF),
            fill("M33 42h11l2 56h-9zM56 42h11l-4 56h-9z", 0xFFFF8FA9),
            fill("M14 36a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z", 0xFFFFE08A),
            fill("M29 26a14 14 0 1 0 28 0a14 14 0 1 0 -28 0z", 0xFFFFE08A),
            fill("M49 28a13 13 0 1 0 26 0a13 13 0 1 0 -26 0z", 0xFFFFE08A),
            fill("M65 37a11 11 0 1 0 22 0a11 11 0 1 0 -22 0z", 0xFFFFE08A),
            fill("M39 38a12 12 0 1 0 24 0a12 12 0 1 0 -24 0z", 0xFFFFE08A),
            fill("M41 30a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFF5BD3D),
            fill("M61 33a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFF5BD3D),
            fill("M24 40a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", 0xFFF5BD3D),
        )),
        "Video Games" to Look(0xFF2340D9, dark = true, art(
            fill("M26 28h48c16 0 22 20 23 40 0 16-14 18-21 6l-5-8H29l-5 8C17 86 3 84 3 68c1-20 7-40 23-40z", 0xFFDFE6FF),
            fill("M29 66h42l5 8c7 12 21 10 21-6 0 26-18 26-25 13l-3-5H31l-3 5C21 94 3 94 3 68c0 16 14 18 21 6z", 0xFF9FB1FF),
            fill("M27 38h8v7h7v8h-7v7h-8v-7h-7v-8h7z", 0xFF1B1622),
            fill("M63 54a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFF5470),
            fill("M73 44a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFFC928),
        )),
        "Series" to Look(0xFFFF8A3D, dark = false, art(
            line("m30 6 20 20L70 6", 0xFF1B1622, 5f),
            fill("M16 24h68a12 12 0 0 1 12 12v42a12 12 0 0 1 -12 12h-68a12 12 0 0 1 -12 -12v-42a12 12 0 0 1 12 -12z", 0xFF1B1622),
            fill("M20 32h44a8 8 0 0 1 8 8v34a8 8 0 0 1 -8 8h-44a8 8 0 0 1 -8 -8v-34a8 8 0 0 1 8 -8z", 0xFFBFF0FF),
            fill("M12 74 34 50l14 14 8-8 16 18a8 8 0 0 1-8 8H20a8 8 0 0 1-8-8z", 0xFF2A93B8),
            fill("M79 43a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFF8A3D),
            fill("M79 58a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFFFFFFFF),
        )),
        "Cryptids" to Look(0xFF12403A, dark = true, art(
            fill("M57 24a17 17 0 1 0 34 0a17 17 0 1 0 -34 0z", 0xFFF7F2C9),
            fill("M14 90V40c0-24 28-26 28-6 0 7-9 8-12 4v52z", 0xFF5FD39A),
            fill("M36 90c0-34 30-34 30 0zM70 90c0-24 22-24 22 0z", 0xFF5FD39A),
            fill("M51 65c12 0 15 12 15 25H54c0-12 0-20-3-25z", 0xFF35A873),
            fill("M29 29a3 3 0 1 0 6 0a3 3 0 1 0 -6 0z", 0xFF12403A),
            fill("M0 86q12-8 25 0t25 0 25 0 25 0v14H0z", 0xFF2B7A86),
        )),
        "Geography" to Look(0xFF7CC6F5, dark = false, art(
            fill("M6 52a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z", 0xFF1D64C4),
            fill("M20 20c16-8 28 0 24 10s-18 8-16 20-10 12-18 18A44 44 0 0 1 20 20zM58 44c12-10 28-4 34-4a44 44 0 0 1-18 48c-8-6-2-16-10-22s-14-14-6-22zM56 10c10 0 20 6 24 12-8 6-24 2-24-12z", 0xFF58C26D),
            fill("M70 13a44 44 0 0 1-40 78c40 0 62-40 40-78z", 0xFF0D2F66, .28f),
        )),
        "Sports" to Look(0xFFCBE44C, dark = false, art(
            fill("M6 50a44 44 0 1 0 88 0a44 44 0 1 0 -88 0z", 0xFFFF7A2F),
            fill("M80 18a44 44 0 0 1-56 68c42 0 68-34 56-68z", 0xFFD95410),
            line("M50 6v88M6 50h88M19 19c22 20 22 42 0 62M81 19c-22 20-22 42 0 62", 0xFF1B1622, 4f),
        )),
        "Music" to Look(0xFFFF9CCF, dark = false, art(
            fill("M4 50a46 46 0 1 0 92 0a46 46 0 1 0 -92 0z", 0xFF1B1622),
            line("M12 50a38 38 0 1 0 76 0a38 38 0 1 0 -76 0z", 0xFF51465F, 2f),
            line("M19 50a31 31 0 1 0 62 0a31 31 0 1 0 -62 0z", 0xFF51465F, 2f),
            line("M26 50a24 24 0 1 0 48 0a24 24 0 1 0 -48 0z", 0xFF51465F, 2f),
            fill("M50 50 22 14a46 46 0 0 1 20-9zM50 50l28 36a46 46 0 0 1-20 9z", 0xFFFFFFFF, .18f),
            fill("M34 50a16 16 0 1 0 32 0a16 16 0 1 0 -32 0z", 0xFFE3263F),
            fill("M46 50a4 4 0 1 0 8 0a4 4 0 1 0 -8 0z", 0xFFFFFFFF),
        )),
        "Literature" to Look(0xFF7A1F3D, dark = true, art(
            fill("M50 24C36 12 18 12 4 16v68c14-4 32-4 46 8 14-12 32-12 46-8V16c-14-4-32-4-46 8z", 0xFFFFF4DF),
            fill("M50 24c14-12 32-12 46-8v68c-14-4-32-4-46 8z", 0xFFF0D5AE),
            line("M14 32c10-2 18 0 26 4M14 45c10-2 18 0 26 4M14 58c10-2 18 0 26 4M60 36c8-4 16-6 26-4M60 49c8-4 16-6 26-4", 0xFF7A1F3D, 3f),
            fill("M70 14h12v46l-6-7-6 7z", 0xFFFF5C5C),
        )),
        "Food & Drink" to Look(0xFFFF6B57, dark = false, art(
            fill("M24 46h52L50 99z", 0xFFE8A24A),
            fill("M50 46h26L50 99z", 0xFFC67D28),
            fill("M16 36a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z", 0xFFFFFFFF),
            fill("M48 36a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z", 0xFFA5E8CF),
            fill("M32 20a18 18 0 1 0 36 0a18 18 0 1 0 -36 0z", 0xFFFFD9E6),
            fill("M48 6a6 6 0 1 0 12 0a6 6 0 1 0 -12 0z", 0xFFB3172F),
            fill("M20 42h60v7H20z", 0xFFF6BF6D),
        )),
        "Animals" to Look(0xFF3FBF7F, dark = false, art(
            fill("M10 8 36 26h28L90 8v44C90 78 66 96 50 96S10 78 10 52z", 0xFFFF8A2B),
            fill("M50 26h14L90 8v44c0 26-24 44-40 44z", 0xFFE86D10),
            fill("M10 54c14-2 30 8 40 40-20-2-40-18-40-40zM90 54c-14-2-30 8-40 40 20-2 40-18 40-40z", 0xFFFFFFFF),
            fill("M28 50a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFF1B1622),
            fill("M62 50a5 5 0 1 0 10 0a5 5 0 1 0 -10 0z", 0xFF1B1622),
            fill("M42 84h16l-8 11z", 0xFF1B1622),
        )),
    )
}
