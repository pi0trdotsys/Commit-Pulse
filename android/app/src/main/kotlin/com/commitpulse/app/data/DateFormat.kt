package com.commitpulse.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun format(pattern: String, date: LocalDate): String = DateTimeFormatter.ofPattern(pattern, AppLanguage.locale).format(date)

/** „27 wrz” albo „27 Sep”. */
fun formatDay(date: LocalDate): String = format("d MMM", date)

/** „21–27 wrz” w obrębie miesiąca, „29 wrz – 5 paź” między miesiącami. */
fun formatRange(from: LocalDate, to: LocalDate): String =
    if (from.year == to.year && from.month == to.month) {
        "${from.dayOfMonth}–${formatDay(to)}"
    } else {
        "${formatDay(from)} – ${formatDay(to)}"
    }
