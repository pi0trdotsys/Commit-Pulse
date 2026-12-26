package com.commitpulse.app.widget

import androidx.compose.ui.unit.dp
import com.commitpulse.app.data.AppLanguage
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.WidgetMode
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.data.estimateTextWidthDp
import com.commitpulse.app.data.summarize
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetContentTest {

    private val today = LocalDate.of(2026, 12, 26)

    @After
    fun backToPolish() = AppLanguage.setForTest(polish = true)

    /** Kroje zmierzone na urządzeniach: wysokość wiersza i szerokość znaku względem wielkości czcionki. */
    private enum class Font(val line: Float, val width: Float) { ROBOTO(1.38f, 0.95f), GOOGLE_SANS(1.5f, 1.05f) }

    private fun metrics(widthDp: Int, heightDp: Int, fontScale: Float = 1f, font: Font = Font.GOOGLE_SANS) =
        Metrics(widthDp.dp, heightDp.dp, fontScale, density = 2.625f) { text, sp, _ ->
            // Launcher zapisuje wielkość czcionki z dokładnością do 1/32768 sp. Inną zmierzylibyśmy, a inną narysował.
            assertEquals("$text: $sp sp", 0f, sp * 32768 % 1f)
            Extent(estimateTextWidthDp(text, sp, fontScale) * font.width, sp * fontScale * font.line)
        }

    /** 23 dni z rzędu; przy 7 dzisiaj ostatnie 7 dni ma o 12 więcej niż poprzednie. */
    private fun history(todayCount: Int) = (182 downTo 0).map { ago ->
        val count = when {
            ago == 0 -> todayCount
            ago == 23 -> 0
            ago < 7 -> 2
            else -> 1
        }
        DayCommit(today.minusDays(ago.toLong()), count)
    }

    private fun Metrics.show(mode: WidgetMode, todayCount: Int = 7, minimal: Boolean = false): Part {
        val history = history(todayCount)
        return content(history, summarize(history, today), WidgetSettings(mode = mode, minimal = minimal))
    }

    private val Part.texts get() = elements.map { it.text }.filter { it.isNotEmpty() }
    private val Part.picture get() = elements.single { it.text.isEmpty() }.size

    /** Wywołuje [check] dla każdego trybu przy wielu rozmiarach widgetu, czcionkach, liczbach i w obu językach. */
    private fun everywhere(check: Metrics.(mode: WidgetMode, minimal: Boolean, content: Part, where: String) -> Unit) {
        for (polish in listOf(true, false)) {
            AppLanguage.setForTest(polish)
            for (font in Font.entries) for (scale in listOf(0.85f, 1f, 1.3f, 1.5f, 2f)) {
                for (w in 40..340 step 15) for (h in 40..340 step 15) {
                    val m = metrics(w, h, scale, font)
                    for (mode in WidgetMode.entries) for (minimal in listOf(false, true)) for (count in listOf(0, 7, 128)) {
                        val where = "$mode minimal=$minimal count=$count ${w}x$h font=$scale $font polish=$polish"
                        m.check(mode, minimal, m.show(mode, count, minimal), where)
                    }
                }
            }
        }
    }

    @Test
    fun `nothing is cut off in any mode, size, font or language`() = everywhere { _, _, content, where ->
        assertTrue("height ${content.height} > $height: $where", content.height <= height + 0.01f)
        assertTrue("width ${content.width} > $width: $where", content.width <= width + 0.01f)
    }

    @Test
    fun `texts do not push the drawing out`() = everywhere { mode, _, content, where ->
        val (least, size) = when (mode) {
            WidgetMode.COUNTER -> return@everywhere
            WidgetMode.SPARKLINE -> Extent(40f, 12f) to content.picture
            WidgetMode.GOAL -> Extent(24f, 24f) to content.picture
            // Kwadraty mają pełne piksele, więc siatka bywa trochę niższa niż miejsce, które dostała.
            WidgetMode.HEATMAP, WidgetMode.HEATMAP_30 -> Extent(7f, 17f) to content.picture
        }
        assertTrue("width ${size.width}: $where", size.width >= minOf(least.width, width) - 0.5f)
        assertTrue("height ${size.height}: $where", size.height >= minOf(least.height, height) - 0.5f)
    }

    @Test
    fun `2x1 widget keeps all its information with a larger font`() {
        val m = metrics(157, 78, fontScale = 1.3f)
        assertEquals(listOf("7", "dziś", "▲", "+12", "🔥", "23d"), m.show(WidgetMode.HEATMAP).texts)
        assertEquals(listOf("30 DNI", "▲", "+12"), m.show(WidgetMode.HEATMAP_30).texts)
        assertEquals(listOf("7", "dziś", "▲", "+12"), m.show(WidgetMode.SPARKLINE).texts)
        assertEquals(listOf("7", "commitów", "dzisiaj", "▲", "+12", "vs poprz. 7 dni"), m.show(WidgetMode.COUNTER).texts)
        assertEquals(listOf("7", "cel 8/dzień", "▲", "+12", "🔥 seria 23 dni"), m.show(WidgetMode.GOAL).texts)
    }

    @Test
    fun `goal mode gives up the streak first, then the change, then the goal`() {
        for (w in 40..340 step 10) for (h in 40..340 step 5) for (scale in listOf(1f, 1.3f, 2f)) {
            val lines = metrics(w, h, scale).show(WidgetMode.GOAL).texts.map {
                when {
                    it == "7" -> "count"
                    it.startsWith("cel") -> "goal"
                    it.startsWith("🔥") -> "streak"
                    else -> "change"
                }
            }.distinct()
            assertEquals("${w}x$h font=$scale", listOf("count", "goal", "change", "streak").take(lines.size), lines)
        }
    }

    @Test
    fun `counter and goal always show the number of today`() {
        for (w in 40..340 step 10) for (h in 40..340 step 5) for (scale in listOf(1f, 1.3f, 2f)) for (count in listOf(0, 7, 128)) {
            for (mode in listOf(WidgetMode.COUNTER, WidgetMode.GOAL)) for (minimal in listOf(false, true)) {
                assertEquals("$mode ${w}x$h font=$scale", "$count", metrics(w, h, scale).show(mode, count, minimal).texts.first())
            }
        }
    }

    @Test
    fun `heatmap drops its header instead of squeezing the grid`() {
        // Ten sam widget: z niższymi wierszami Roboto siatka ma pod nagłówkiem 25 dp, a z Google Sans zostałoby 21 dp.
        assertEquals("7", metrics(61, 96, font = Font.ROBOTO).show(WidgetMode.HEATMAP).texts.first())
        assertEquals(emptyList<String>(), metrics(61, 96, font = Font.GOOGLE_SANS).show(WidgetMode.HEATMAP).texts)
    }

    @Test
    fun `sparkline puts the number next to the chart when it does not fit above`() {
        for (minimal in listOf(false, true)) for (scale in listOf(1f, 1.3f)) {
            assertEquals("7", metrics(110, 45, scale).show(WidgetMode.SPARKLINE, minimal = minimal).texts.first())
        }
    }

    @Test
    fun `counter shows the weekly change even in a 1x1 widget with a larger font`() {
        for (scale in listOf(1f, 1.3f)) for (w in 57..340 step 10) for (h in 70..340 step 10) {
            val texts = metrics(w, h, scale).show(WidgetMode.COUNTER).texts
            assertTrue("${w}x$h font=$scale: $texts", "▲" in texts)
        }
    }
}
