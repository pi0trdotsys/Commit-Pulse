package com.commitpulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.commitpulse.app.data.CommitSummary
import com.commitpulse.app.data.DEFAULT_DIGEST_HOUR
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.data.lastN
import com.commitpulse.app.data.normalizeHour
import com.commitpulse.app.ui.components.Chip
import com.commitpulse.app.ui.components.ChipRow
import com.commitpulse.app.ui.components.HeatmapStrip
import com.commitpulse.app.ui.components.NotificationMock
import com.commitpulse.app.ui.components.PhoneFrame
import com.commitpulse.app.ui.components.Section
import com.commitpulse.app.ui.theme.WidgetColors
import com.commitpulse.app.ui.theme.widgetTheme

private val DAY_LABELS = listOf("Pn", "Wt", "Śr", "Cz", "Pt", "So", "Nd")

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
        PhoneFrame(statusLabel = "Pon 9:00") {
            NotificationMock(history = history, pal = pal, modifier = Modifier.width(230.dp))
        }

        Section(title = "Podsumowanie tygodnia", hint = "Miniony tydzień Pn–Nd porównany z tygodniem wcześniej.") {
            Card {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Włącz cotygodniowe podsumowanie", fontSize = 14.sp)
                    Switch(checked = settings.weeklyDigest, onCheckedChange = { v -> onUpdate { it.copy(weeklyDigest = v) } })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dzień", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                ChipRow {
                    DAY_LABELS.forEachIndexed { i, label ->
                        Chip(settings.digestDay == i + 1, { onUpdate { it.copy(digestDay = i + 1) } }, label)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Godzina", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                HourField(settings.digestHour) { hour -> onUpdate { it.copy(digestHour = hour) } }
            }
        }

        Section(title = "Alerty dodatkowe") {
            Card {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Seria zagrożona", fontSize = 14.sp)
                            Text("Ping o 20:00, jeśli masz serię, a dziś jeszcze brak kontrybucji.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertStreak, onCheckedChange = { v -> onUpdate { it.copy(alertStreak = v) } })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Cel dzienny osiągnięty", fontSize = 14.sp)
                            Text("Krótkie potwierdzenie po ${settings.goal} commitach.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertGoal, onCheckedChange = { v -> onUpdate { it.copy(alertGoal = v) } })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Motywujące kamienie milowe", fontSize = 14.sp)
                            Text("Nowe rekordy serii (7, 14, 30 dni…) i rekordy dnia.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                        Switch(checked = settings.alertMilestones, onCheckedChange = { v -> onUpdate { it.copy(alertMilestones = v) } })
                    }
                }
            }
        }

        Section(
            title = "Ostatnie 14 dni",
            hint = "Dynamiczne porównanie: ostatnie 7 dni vs poprzednie 7 — aktualizuje się codziennie, nie czeka na poniedziałek.",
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
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("Ostatnie 7 dni: ${summary.last7}", fontSize = 12.sp, color = com.commitpulse.app.ui.theme.WidgetColors.fg)
                    Text("Wcześniejsze 7 dni: ${summary.previous7}", fontSize = 12.sp, color = com.commitpulse.app.ui.theme.WidgetColors.fg)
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
        Text("Wpisz godzinę jako GG:MM. Do tego czasu obowiązuje $saved.", fontSize = 11.sp, color = WidgetColors.trendDown)
    }
}
