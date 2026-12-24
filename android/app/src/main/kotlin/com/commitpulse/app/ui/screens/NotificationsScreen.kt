package com.commitpulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commitpulse.app.data.CommitSummary
import com.commitpulse.app.data.DEFAULT_DIGEST_HOUR
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.WEEKDAYS
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.data.commitsWord
import com.commitpulse.app.data.lastN
import com.commitpulse.app.data.normalizeHour
import com.commitpulse.app.data.tr
import com.commitpulse.app.ui.components.Chip
import com.commitpulse.app.ui.components.ChipRow
import com.commitpulse.app.ui.components.HeatmapStrip
import com.commitpulse.app.ui.components.NotificationMock
import com.commitpulse.app.ui.components.PhoneFrame
import com.commitpulse.app.ui.components.Section
import com.commitpulse.app.ui.theme.WidgetColors
import com.commitpulse.app.ui.theme.widgetTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationsScreen(
    settings: WidgetSettings,
    history: List<DayCommit>,
    summary: CommitSummary,
    onUpdate: ((WidgetSettings) -> WidgetSettings) -> Unit,
) {
    val pal = widgetTheme(LocalContext.current, settings).palette

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        PhoneFrame(statusLabel = tr("Pon 9:00", "Mon 9:00")) {
            NotificationMock(history = history, pal = pal, modifier = Modifier.width(230.dp))
        }

        Section(
            title = tr("Podsumowanie tygodnia", "Weekly summary"),
            hint = tr("Miniony tydzień Pn–Nd porównany z tygodniem wcześniej.", "Last week, Mon–Sun, compared with the week before."),
        ) {
            Card {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr("Włącz cotygodniowe podsumowanie", "Send a weekly summary"), Modifier.weight(1f).padding(end = 12.dp), fontSize = 14.sp)
                    Switch(checked = settings.weeklyDigest, onCheckedChange = { v -> onUpdate { it.copy(weeklyDigest = v) } })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Dzień", "Day"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                ChipRow {
                    WEEKDAYS.forEachIndexed { i, label ->
                        Chip(settings.digestDay == i + 1, { onUpdate { it.copy(digestDay = i + 1) } }, label)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Godzina", "Time"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                HourField(settings.digestHour) { hour -> onUpdate { it.copy(digestHour = hour) } }
            }
        }

        Section(title = tr("Alerty dodatkowe", "More alerts")) {
            Card {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(tr("Seria zagrożona", "Streak at risk"), fontSize = 14.sp)
                            Text(tr("Ping o 20:00, jeśli masz serię, a dziś jeszcze brak kontrybucji.", "A ping at 20:00 if you have a streak and no contributions yet today."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertStreak, onCheckedChange = { v -> onUpdate { it.copy(alertStreak = v) } })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(tr("Cel dzienny osiągnięty", "Daily goal reached"), fontSize = 14.sp)
                            Text(tr("Krótkie potwierdzenie po ${settings.goal} commitach.", "A short note after ${settings.goal} ${commitsWord(settings.goal)}."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertGoal, onCheckedChange = { v -> onUpdate { it.copy(alertGoal = v) } })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(tr("Motywujące kamienie milowe", "Milestones"), fontSize = 14.sp)
                            Text(tr("Nowe rekordy serii (7, 14, 30 dni…) i rekordy dnia.", "Streaks of 7, 14, 30 days… and daily records."), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertMilestones, onCheckedChange = { v -> onUpdate { it.copy(alertMilestones = v) } })
                    }
                }
            }
        }

        Section(
            title = tr("Ostatnie 14 dni", "Last 14 days"),
            hint = tr(
                "Dynamiczne porównanie: ostatnie 7 dni vs poprzednie 7 — aktualizuje się codziennie, nie czeka na poniedziałek.",
                "The last 7 days vs the previous 7 — it moves every day and does not wait for Monday.",
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(com.commitpulse.app.ui.theme.WidgetColors.deep)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                HeatmapStrip(history.lastN(14), pal.heat, 20.dp, 5.dp, 4.dp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(tr("Ostatnie 7 dni", "Last 7 days") + ": ${summary.last7}", fontSize = 12.sp, color = com.commitpulse.app.ui.theme.WidgetColors.fg)
                    Text(tr("Wcześniejsze 7 dni", "Previous 7 days") + ": ${summary.previous7}", fontSize = 12.sp, color = com.commitpulse.app.ui.theme.WidgetColors.fg)
                    Text(summary.trend.diffLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = pal.accent)
                }
            }
        }
    }
}

/** W trakcie wpisywania pole może zawierać „09:”, ale zapisujemy tylko pełną, poprawną godzinę. */
@Composable
private fun HourField(saved: String, onSave: (String) -> Unit) {
    var input by remember(saved) { mutableStateOf(saved) }
    val valid = normalizeHour(input) != null

    OutlinedTextField(
        value = input,
        onValueChange = { new ->
            input = new
            normalizeHour(new)?.let(onSave)
        },
        modifier = Modifier.width(120.dp),
        singleLine = true,
        isError = !valid,
        placeholder = { Text(DEFAULT_DIGEST_HOUR) },
    )
    if (!valid) {
        Text(tr("Wpisz godzinę jako GG:MM. Do tego czasu obowiązuje $saved.", "Enter the time as HH:MM. Until then it stays at $saved."), fontSize = 11.sp, color = WidgetColors.trendDown)
    }
}
