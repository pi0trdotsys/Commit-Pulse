package com.commitpulse.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commitpulse.app.data.CommitSummary
import com.commitpulse.app.data.contributions
import com.commitpulse.app.data.days
import com.commitpulse.app.data.formatDay
import com.commitpulse.app.data.formatRange
import com.commitpulse.app.data.tr
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val SYNC_TIME = DateTimeFormatter.ofPattern("HH:mm")

/** Rozbicie wskaźników widgetu na konkretne liczby i daty + wyjaśnienie, jak są liczone. */
@Composable
fun StatsExplanation(summary: CommitSummary, lastSyncEpochMs: Long?) {
    val s = summary
    val trend = s.trend
    val trendValue = trend.percentLabel?.let { "${trend.diffLabel} (${it})" } ?: trend.diffLabel

    Card {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StatLine(tr("Dziś", "Today"), formatDay(s.today), contributions(s.todayCount))
            StatLine(
                tr("Seria", "Streak"),
                s.streakStart?.let { tr("od ${formatDay(it)}", "since ${formatDay(it)}") } ?: tr("brak aktywnej serii", "no active streak"),
                days(s.streak),
            )
            StatLine(tr("Ostatnie 7 dni", "Last 7 days"), formatRange(s.last7From, s.today), contributions(s.last7))
            StatLine(tr("Poprzednie 7 dni", "Previous 7 days"), formatRange(s.previous7From, s.previous7To), contributions(s.previous7))
            StatLine("Trend", tr("ostatnie 7 vs poprzednie 7", "last 7 vs previous 7"), trendValue)

            HorizontalDivider()

            Explanation(
                "Trend",
                tr(
                    "Suma z ostatnich 7 dni (razem z dzisiejszym) minus suma z 7 dni wcześniej. " +
                        "Okno przesuwa się codziennie, więc nie zeruje się w poniedziałek rano.",
                    "The sum of the last 7 days (including today) minus the sum of the 7 days before. " +
                        "The window moves every day, so it does not drop to zero on Monday morning.",
                ),
            )
            Explanation(
                tr("Różnica czy procent?", "Difference or percentage?"),
                buildString {
                    append(
                        tr(
                            "Różnica mówi wprost, o ile kontrybucji więcej lub mniej niż tydzień wcześniej. ",
                            "The difference says directly how many more or fewer contributions there are than a week earlier. ",
                        ),
                    )
                    append(tr("Procent przy małej bazie bywa ogromny", "With a small base the percentage can be huge"))
                    if (trend.percent != null && s.previous7 in 1..9) {
                        append(tr(" — u Ciebie ", " — for you "))
                        append("${s.previous7} → ${s.last7}")
                        append(tr(" to ", " is "))
                        append(trend.percentLabel)
                    }
                    append(tr(", dlatego domyślnie widget pokazuje różnicę. ", ", so by default the widget shows the difference. "))
                    append(
                        tr(
                            "Gdy w poprzednich 7 dniach nie było nic, procentu nie da się policzyć — wtedy zawsze widać różnicę.",
                            "When there was nothing in the previous 7 days, no percentage can be worked out, so you always see the difference.",
                        ),
                    )
                },
            )
            Explanation(
                tr("Seria", "Streak"),
                tr(
                    "Liczba dni z rzędu z co najmniej jedną kontrybucją. Dopóki dzisiejszy dzień trwa, " +
                        "brak kontrybucji dziś nie przerywa serii — liczy się od wczoraj.",
                    "The number of days in a row with at least one contribution. Until today is over, " +
                        "having none today does not break the streak — it is counted from yesterday.",
                ),
            )
            Explanation(
                tr("Źródło danych", "Where the data comes from"),
                tr(
                    "Kalendarz kontrybucji z Twojego profilu GitHub — ta sama zielona siatka: commity, pull requesty, " +
                        "issues i code review. Prywatne repozytoria liczą się tylko przy włączonej opcji " +
                        "„Private contributions” w ustawieniach profilu. Kolor kwadratu to intensywność względem " +
                        "najaktywniejszego dnia widocznego na siatce.",
                    "The contribution calendar from your GitHub profile — the same green grid: commits, pull requests, " +
                        "issues and code reviews. Private repositories count only if “Private contributions” " +
                        "is turned on in your profile settings. The colour of a square shows how it compares with " +
                        "the busiest day visible in the grid.",
                ),
            )
            Text(
                lastSyncEpochMs?.let {
                    val time = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())
                    tr("Ostatnia synchronizacja", "Last sync") + ": ${formatDay(time.toLocalDate())}, ${SYNC_TIME.format(time)}"
                } ?: tr("Jeszcze nie zsynchronizowano z GitHubem.", "Not synced with GitHub yet."),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}

@Composable
private fun StatLine(label: String, detail: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Explanation(title: String, body: String) {
    Column {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}
