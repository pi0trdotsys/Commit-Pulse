package com.commitpulse.app.github

import com.commitpulse.app.data.tr

/**
 * Własne komunikaty o błędach. Ostatni błąd jest zapisany jako tekst, więc przed pokazaniem [inCurrentLanguage]
 * zamienia go na wybrany język, także ten zapisany przez starszą wersję. Treści od GitHuba zostają bez zmian.
 */
object GitHubErrors {
    private val texts = listOf(
        "Brak zapisanego tokenu GitHub." to "No GitHub token saved.",
        "Nie udało się odczytać odpowiedzi GitHub API." to "Could not read the reply from the GitHub API.",
        "Nieznany błąd sieci." to "Unknown network error.",
    )

    val noToken: String get() = show(0)
    val unreadable: String get() = show(1)
    val unknown: String get() = show(2)

    fun inCurrentLanguage(stored: String): String {
        val known = texts.indexOfFirst { stored == it.first || stored == it.second }
        return if (known < 0) stored else show(known)
    }

    private fun show(index: Int) = texts[index].let { (pl, en) -> tr(pl, en) }
}
