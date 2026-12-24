package com.commitpulse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commitpulse.app.data.CommitSummary
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.GRID_WEEK_OPTIONS
import com.commitpulse.app.data.Palette
import com.commitpulse.app.data.Range
import com.commitpulse.app.data.RefreshInterval
import com.commitpulse.app.data.Surface as SurfaceOption
import com.commitpulse.app.data.TapAction
import com.commitpulse.app.data.TrendFormat
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.data.commitsWord
import com.commitpulse.app.data.days
import com.commitpulse.app.data.hexToRgb
import com.commitpulse.app.data.isValidHexColor
import com.commitpulse.app.data.normalizeHexColor
import com.commitpulse.app.data.tr
import com.commitpulse.app.ui.components.Chip
import com.commitpulse.app.ui.components.ChipRow
import com.commitpulse.app.ui.components.Section
import com.commitpulse.app.ui.components.SwitchRow
import com.commitpulse.app.ui.components.WidgetShowcase
import com.commitpulse.app.ui.theme.WidgetColors
import com.commitpulse.app.ui.theme.isMaterialYouSupported
import com.commitpulse.app.ui.theme.paletteFor
import com.commitpulse.app.ui.theme.widgetTheme

@Composable
fun PersonalizationScreen(
    settings: WidgetSettings,
    history: List<DayCommit>,
    summary: CommitSummary,
    onUpdate: ((WidgetSettings) -> WidgetSettings) -> Unit,
) {
    val theme = widgetTheme(LocalContext.current, settings)

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        WidgetShowcase(settings, history)

        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SwitchRow(
                    title = tr("Styl minimalistyczny", "Minimal style"),
                    subtitle = tr("Sama siatka, krzywa albo liczba — bez etykiet, trendu i serii.", "Just the grid, line or number — no labels, trend or streak."),
                    checked = settings.minimal,
                    onCheckedChange = { v -> onUpdate { it.copy(minimal = v) } },
                )
                SwitchRow(
                    title = "Material You",
                    subtitle = if (isMaterialYouSupported) {
                        tr("Kolory widgetu i aplikacji dopasowane do tapety.", "Widget and app colours matched to your wallpaper.")
                    } else {
                        tr("Wymaga Androida 12 lub nowszego.", "Needs Android 12 or newer.")
                    },
                    checked = settings.materialYou && isMaterialYouSupported,
                    onCheckedChange = { v -> onUpdate { it.copy(materialYou = v) } },
                    enabled = isMaterialYouSupported,
                )
            }
        }

        Section(
            title = tr("Paleta", "Palette"),
            hint = if (settings.materialYou && isMaterialYouSupported) {
                tr(
                    "Kolory z tapety (Material You). Wyłącz Material You, żeby wybrać własną paletę.",
                    "Colours from the wallpaper (Material You). Turn Material You off to pick your own palette.",
                )
            } else {
                null
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!(settings.materialYou && isMaterialYouSupported)) {
                    ChipRow {
                        Palette.entries.forEach { p ->
                            Chip(
                                active = settings.palette == p,
                                onClick = { onUpdate { it.copy(palette = p) } },
                                label = paletteFor(p, settings.customColorHex).displayName,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    theme.heat.forEach { c ->
                        Box(modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(c))
                    }
                }
            }
        }

        if (!(settings.materialYou && isMaterialYouSupported)) {
            Section(
                title = tr("Własny kolor (HEX)", "Custom colour (HEX)"),
                hint = tr("Wybierz paletę „Własny” powyżej, żeby użyć go w widgecie.", "Pick the “Custom” palette above to use it in the widget."),
            ) {
                HexColorField(settings, onUpdate)
            }
        }

        Section(
            title = tr("Tygodnie na heatmapie", "Weeks in the heatmap"),
            hint = tr(
                "Mniej tygodni = większe kwadraty. „Auto” mieści tyle tygodni, ile pozwala rozmiar widgetu.",
                "Fewer weeks = bigger squares. “Auto” fits as many weeks as the size of the widget allows.",
            ),
        ) {
            ChipRow {
                GRID_WEEK_OPTIONS.forEach { weeks ->
                    Chip(
                        active = settings.gridWeeks == weeks,
                        onClick = { onUpdate { it.copy(gridWeeks = weeks) } },
                        label = if (weeks == 0) "Auto" else tr("$weeks tyg.", "$weeks weeks"),
                    )
                }
            }
        }

        Section(
            title = tr("Wskaźnik trendu", "Trend"),
            hint = tr(
                "Ostatnie 7 dni vs 7 dni wcześniej (${summary.last7} vs ${summary.previous7}). Szczegóły w zakładce Podgląd.",
                "The last 7 days vs the 7 days before (${summary.last7} vs ${summary.previous7}). Details are in the Preview tab.",
            ),
        ) {
            ChipRow {
                Chip(
                    settings.trendFormat == TrendFormat.DIFF,
                    { onUpdate { it.copy(trendFormat = TrendFormat.DIFF) } },
                    tr("Różnica", "Difference") + " (${summary.trend.diffLabel})",
                )
                Chip(
                    settings.trendFormat == TrendFormat.PERCENT,
                    { onUpdate { it.copy(trendFormat = TrendFormat.PERCENT) } },
                    tr("Procent", "Percentage") + " (${summary.trend.percentLabel ?: tr("brak bazy", "no base")})",
                )
            }
        }

        Section(title = tr("Tło widgetu", "Widget background")) {
            ChipRow {
                Chip(settings.surface == SurfaceOption.TRANSPARENT, { onUpdate { it.copy(surface = SurfaceOption.TRANSPARENT) } }, tr("Przezroczyste", "Transparent"))
                Chip(settings.surface == SurfaceOption.CARD, { onUpdate { it.copy(surface = SurfaceOption.CARD) } }, tr("Karta", "Card"))
                Chip(settings.surface == SurfaceOption.DARK, { onUpdate { it.copy(surface = SurfaceOption.DARK) } }, tr("Ciemna karta", "Dark card"))
            }
        }

        Section(title = tr("Cel dzienny", "Daily goal") + " — ${settings.goal} ${commitsWord(settings.goal)}") {
            Slider(
                value = settings.goal.toFloat(),
                onValueChange = { onUpdate { s -> s.copy(goal = it.toInt().coerceIn(1, 20)) } },
                valueRange = 1f..20f,
                steps = 18,
            )
        }

        Section(title = tr("Zakres sparkline", "Sparkline range")) {
            ChipRow {
                Range.entries.forEach { r ->
                    Chip(settings.range == r, { onUpdate { it.copy(range = r) } }, days(r.days))
                }
            }
        }

        Section(title = tr("Odświeżanie", "Refresh")) {
            ChipRow {
                Chip(settings.refresh == RefreshInterval.FIFTEEN_MIN, { onUpdate { it.copy(refresh = RefreshInterval.FIFTEEN_MIN) } }, "15 min")
                Chip(settings.refresh == RefreshInterval.ONE_HOUR, { onUpdate { it.copy(refresh = RefreshInterval.ONE_HOUR) } }, tr("1 godz.", "1 hour"))
                Chip(settings.refresh == RefreshInterval.SIX_HOURS, { onUpdate { it.copy(refresh = RefreshInterval.SIX_HOURS) } }, tr("6 godz.", "6 hours"))
            }
        }

        Section(title = tr("Akcja tapnięcia", "When you tap the widget")) {
            ChipRow {
                Chip(settings.tapAction == TapAction.OPEN_APP, { onUpdate { it.copy(tapAction = TapAction.OPEN_APP) } }, tr("Otwórz aplikację", "Open the app"))
                Chip(settings.tapAction == TapAction.OPEN_PROFILE, { onUpdate { it.copy(tapAction = TapAction.OPEN_PROFILE) } }, tr("Profil GitHub", "GitHub profile"))
                Chip(settings.tapAction == TapAction.REFRESH, { onUpdate { it.copy(tapAction = TapAction.REFRESH) } }, tr("Odśwież", "Refresh"))
            }
        }
    }
}

@Composable
private fun HexColorField(settings: WidgetSettings, onUpdate: ((WidgetSettings) -> WidgetSettings) -> Unit) {
    var hexInput by remember(settings.customColorHex) { mutableStateOf(settings.customColorHex) }
    val valid = isValidHexColor(hexInput)
    val swatch = hexToRgb(hexInput)?.let { Color(it.r, it.g, it.b) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(swatch ?: WidgetColors.muted)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
            )
            OutlinedTextField(
                value = hexInput,
                onValueChange = { new ->
                    hexInput = new
                    normalizeHexColor(new)?.let { normalized ->
                        onUpdate { it.copy(palette = Palette.CUSTOM, customColorHex = normalized) }
                    }
                },
                singleLine = true,
                isError = !valid,
                placeholder = { Text(tr("np. #37D880", "e.g. #37D880")) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (!valid) {
            Text(tr("Nieprawidłowy format — użyj #RGB lub #RRGGBB.", "Wrong format — use #RGB or #RRGGBB."), fontSize = 11.sp, color = WidgetColors.trendDown)
        }
    }
}
