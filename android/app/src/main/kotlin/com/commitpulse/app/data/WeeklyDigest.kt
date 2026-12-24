package com.commitpulse.app.data

data class WeeklyDigestText(val headline: String, val comparison: String)

/** Treść cotygodniowego podsumowania: miniony tydzień Pn–Nd vs tydzień wcześniej. */
fun weeklyDigestText(week: CalendarWeekSummary): WeeklyDigestText {
    val t = week.trend
    val range = formatRange(week.weekStart, week.weekEnd)
    val count = contributions(t.current)
    val comparison = when (t.direction) {
        TrendDirection.FLAT -> tr("tyle samo co tydzień wcześniej (${t.previous})", "same as the week before (${t.previous})")
        else -> tr("${t.diffLabel} vs tydzień wcześniej (${t.previous})", "${t.diffLabel} vs the week before (${t.previous})")
    }
    return WeeklyDigestText(
        headline = tr("Miniony tydzień ($range): $count", "Last week ($range): $count"),
        comparison = comparison,
    )
}
