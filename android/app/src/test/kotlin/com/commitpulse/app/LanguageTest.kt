package com.commitpulse.app

import com.commitpulse.app.data.AppLanguage
import com.commitpulse.app.data.CalendarWeekSummary
import com.commitpulse.app.data.MODES
import com.commitpulse.app.data.Palette
import com.commitpulse.app.data.Trend
import com.commitpulse.app.data.WEEKDAYS
import com.commitpulse.app.data.commitsWord
import com.commitpulse.app.data.contributions
import com.commitpulse.app.data.days
import com.commitpulse.app.data.formatRange
import com.commitpulse.app.data.weeklyDigestText
import com.commitpulse.app.github.GitHubErrors
import com.commitpulse.app.ui.theme.paletteFor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** Aplikacja mówi po polsku i po angielsku, a zmiana języka nie rusza zapisanych danych. */
class LanguageTest {

    @After
    fun backToPolish() = AppLanguage.setForTest(polish = true)

    @Test
    fun `liczebniki w obu jezykach`() {
        assertEquals(listOf("1 dzień", "2 dni", "5 dni"), listOf(1, 2, 5).map(::days))
        assertEquals(listOf("commit", "commity", "commitów"), listOf(1, 3, 8).map(::commitsWord))
        assertEquals("22 kontrybucje", contributions(22))
        AppLanguage.setForTest(polish = false)
        assertEquals(listOf("0 days", "1 day", "2 days"), listOf(0, 1, 2).map(::days))
        assertEquals(listOf("commits", "commit", "commits"), listOf(0, 1, 8).map(::commitsWord))
        assertEquals(listOf("1 contribution", "22 contributions"), listOf(1, 22).map(::contributions))
    }

    @Test
    fun `podsumowanie tygodnia po angielsku`() {
        AppLanguage.setForTest(polish = false)
        val text = weeklyDigestText(CalendarWeekSummary(LocalDate.of(2026, 9, 21), Trend(34, 6)))
        assertEquals("Last week (21–27 Sep): 34 contributions", text.headline)
        assertEquals("+28 vs the week before (6)", text.comparison)
        assertEquals("29 Sep – 5 Oct", formatRange(LocalDate.of(2026, 9, 29), LocalDate.of(2026, 10, 5)))
    }

    @Test
    fun `nazwy zmieniaja sie razem z jezykiem`() {
        val polishModes = MODES.map { it.name to it.desc }
        val polishDays = WEEKDAYS
        assertEquals("Własny", paletteFor(Palette.CUSTOM, "#37D880").displayName)

        AppLanguage.setForTest(polish = false)
        assertEquals("Custom", paletteFor(Palette.CUSTOM, "#37D880").displayName)
        assertEquals(listOf(7, 7), listOf(polishDays.size, WEEKDAYS.size))
        assertEquals("Mo", WEEKDAYS.first())
        assertTrue(MODES.map { it.name to it.desc }.none { it in polishModes })
    }

    @Test
    fun `zapisany blad pokazuje sie w wybranym jezyku`() {
        val old = "Brak zapisanego tokenu GitHub."
        assertEquals(old, GitHubErrors.inCurrentLanguage(old))
        AppLanguage.setForTest(polish = false)
        assertEquals("No GitHub token saved.", GitHubErrors.inCurrentLanguage(old))
        assertEquals("Bad credentials", GitHubErrors.inCurrentLanguage("Bad credentials"))
        val savedInEnglish = GitHubErrors.unknown
        AppLanguage.setForTest(polish = true)
        assertEquals("Nieznany błąd sieci.", GitHubErrors.inCurrentLanguage(savedInEnglish))
    }

    /** `tr()` wymaga obu języków; ten test pilnuje, żeby nikt nie wpisał polskiego napisu z jej pominięciem. */
    @Test
    fun `polskie napisy stoja tylko obok angielskich`() {
        val missing = File("src/main/kotlin").walk().filter { it.extension == "kt" }.flatMap { file ->
            val code = file.readText()
                .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
                .replace(Regex("(?m)^\\s*//.*$|\\s// .*$"), "")
                .replace(Regex("\"[^\"]*\" to \"[^\"]*\""), "")
            Regex("\"[^\"\\n]*[ąćęłńóśźżĄĆĘŁŃÓŚŹŻ][^\"\\n]*\"").findAll(withoutPairs(code)).map { "${file.name}: ${it.value}" }
        }.toList()
        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `w parach nie ma pustych ani jednakowych tekstow`() {
        val pair = Regex("\\btr\\(\\s*\"([^\"]*)\",\\s*\"([^\"]*)\",?\\s*\\)")
        val pairs = File("src/main/kotlin").walk().filter { it.extension == "kt" }.flatMap { pair.findAll(it.readText()) }.toList()
        assertTrue("znalezione pary: ${pairs.size}", pairs.size > 80)
        assertEquals(emptyList<String>(), pairs.filter { it.groupValues[2].isBlank() || it.groupValues[1] == it.groupValues[2] }.map { it.value })
    }

    @Test
    fun `zasoby maja te same napisy w obu jezykach`() {
        fun names(dir: String) = Regex("<string name=\"(\\w+)\"(?! translatable=\"false\")>[^<]+<")
            .findAll(File("src/main/res/$dir/strings.xml").readText()).map { it.groupValues[1] }.toSet()
        assertEquals(names("values"), names("values-pl"))
        assertTrue(names("values").isNotEmpty())
    }

    /** Kod bez wywołań `tr(…)` razem z ich zawartością. */
    private fun withoutPairs(code: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < code.length) {
            val call = code.startsWith("tr(", i) && (i == 0 || !code[i - 1].isLetterOrDigit())
            if (!call) {
                out.append(code[i++])
                continue
            }
            var depth = 0
            i += 2
            do {
                if (code[i] == '(') depth++
                if (code[i] == ')') depth--
                i++
            } while (depth > 0 && i < code.length)
        }
        return out.toString()
    }
}
