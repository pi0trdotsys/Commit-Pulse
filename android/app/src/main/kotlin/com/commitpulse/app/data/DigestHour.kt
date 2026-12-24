package com.commitpulse.app.data

const val DEFAULT_DIGEST_HOUR = "09:00"

private val HOUR = Regex("""(\d{1,2}):(\d{2})""")

/** „9:05” → „09:05”. Null, gdy to nie jest godzina od 00:00 do 23:59, np. w trakcie wpisywania. */
fun normalizeHour(input: String): String? {
    val (h, m) = HOUR.matchEntire(input.trim())?.destructured ?: return null
    return if (h.toInt() <= 23 && m.toInt() <= 59) "${h.padStart(2, '0')}:$m" else null
}
