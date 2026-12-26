package com.commitpulse.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import com.commitpulse.app.commitPulseApp
import com.commitpulse.app.data.AppLanguage
import com.commitpulse.app.data.CommitSummary
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.HeaderLayout
import com.commitpulse.app.data.Surface as WidgetSurface
import com.commitpulse.app.data.TapAction
import com.commitpulse.app.data.Trend
import com.commitpulse.app.data.TrendDirection
import com.commitpulse.app.data.TrendFormat
import com.commitpulse.app.data.WidgetMode
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.data.asDateMap
import com.commitpulse.app.data.buildGridCells
import com.commitpulse.app.data.chooseHeaderLayout
import com.commitpulse.app.data.commitsWord
import com.commitpulse.app.data.computeGridLayout
import com.commitpulse.app.data.days
import com.commitpulse.app.data.lastN
import com.commitpulse.app.data.summarize
import com.commitpulse.app.data.tr
import com.commitpulse.app.ui.MainActivity
import com.commitpulse.app.ui.theme.WidgetTheme
import com.commitpulse.app.ui.theme.widgetTheme
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val LABEL_SP = 8f
private const val DELTA_SP = 9f
private const val BADGE_SP = 9f
private const val ROW_GAP_DP = 2f
private const val SECTION_GAP_DP = 4f

/** Mniejszej dzisiejszej liczby nie pokazujemy obok podpisu ani zmiany: wtedy lepiej z czegoś zrezygnować. */
private const val MIN_COUNT_SP = 14f

/** Nagłówek jest nad siatką, gdy według szacunku zostaje jej 24 dp. Dokładnie zmierzona może być odrobinę niższa. */
private const val MIN_GRID_DP = 24f
private const val MIN_EXACT_GRID_DP = 22f
private const val MIN_CHART_DP = 12f
private const val MIN_CHART_WIDTH_DP = 40f
private const val MAX_RING_DP = 72f

class CommitPulseWidget : GlanceAppWidget() {

    /** Rzeczywisty rozmiar widgetu (nie zadeklarowane minimum) — cały układ liczony jest z niego. */
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = context.commitPulseApp().settingsRepository
        val initialSettings = repository.currentSettings()
        val initialHistory = repository.historyFlow.first()

        provideContent {
            // Glance utrzymuje sesję widgetu i przy update() tylko rekomponuje treść, bez ponownego
            // provideGlance — dlatego stan musi być obserwowany tutaj, a nie odczytany raz wyżej.
            val settings by repository.settingsFlow.collectAsState(initialSettings)
            val history by repository.historyFlow.collectAsState(initialHistory)
            val polish by AppLanguage.polish.collectAsState()
            // key: zmiana języka przerysowuje całą treść, bo napisy nie są parametrami.
            key(polish) { CommitPulseWidgetContent(settings, history, LocalDate.now(), widgetTheme(context, settings)) }
        }
    }
}

@Composable
private fun rememberMetrics(): Metrics {
    val size = LocalSize.current
    val context = LocalContext.current
    val resources = context.resources
    return Metrics(size.width, size.height, resources.configuration.fontScale, resources.displayMetrics.density, SystemTextRuler(context))
}

@Composable
private fun tapAction(action: TapAction): Action {
    val context = LocalContext.current
    return when (action) {
        TapAction.OPEN_APP -> actionStartActivity(Intent(context, MainActivity::class.java))
        TapAction.OPEN_PROFILE -> actionRunCallback<OpenProfileAction>()
        TapAction.REFRESH -> actionRunCallback<RefreshWidgetAction>()
    }
}

/** Cała treść widgetu; [interactive] = false dla podglądu w aplikacji (bez akcji tapnięcia). */
@Composable
internal fun CommitPulseWidgetContent(
    settings: WidgetSettings,
    history: List<DayCommit>,
    today: LocalDate,
    theme: WidgetTheme,
    interactive: Boolean = true,
) {
    val bg = when (settings.surface) {
        WidgetSurface.TRANSPARENT -> ColorProvider(Color.Transparent)
        WidgetSurface.CARD -> ColorProvider(theme.card.copy(alpha = 0.92f))
        WidgetSurface.DARK -> ColorProvider(theme.deep)
    }
    val m = rememberMetrics()
    val summary = summarize(history, today)
    val base = GlanceModifier.fillMaxSize().background(bg).cornerRadius(14.dp).padding(m.padding)

    CompositionLocalProvider(LocalWidgetTheme provides theme) {
        Box(modifier = if (interactive) base.clickable(tapAction(settings.tapAction)) else base) {
            m.content(history, summary, settings).draw()
        }
    }
}

/** Treść wybranego trybu. Zawsze mieści się w [Metrics.width] x [Metrics.height]. */
internal fun Metrics.content(history: List<DayCommit>, s: CommitSummary, settings: WidgetSettings): Part = when (settings.mode) {
    WidgetMode.HEATMAP -> heatmap(history, s, settings)
    WidgetMode.SPARKLINE -> sparkline(history.lastN(settings.range.days), s, settings)
    WidgetMode.COUNTER -> counter(s, settings)
    WidgetMode.GOAL -> goal(s, settings)
    WidgetMode.HEATMAP_30 -> heatmap30(history, s, settings)
}

// --- Wspólne elementy ---

private val todayLabel: String get() = tr("dziś", "today")

/**
 * Dzisiejsza liczba, w razie potrzeby mniejsza niż [sp], z podpisem „dziś”. Podpis znika, gdy przez niego liczba
 * byłaby nieczytelna; null, gdy i to nie pomaga.
 */
private fun Metrics.todayCount(
    count: Int,
    sp: Float,
    maxWidth: Float = width,
    maxHeight: Float = height,
    withLabel: Boolean = true,
): Part? {
    fun number(maxWidth: Float) = spToFit("$count", sp, maxWidth, maxHeight)
        .takeIf { it >= min(sp, MIN_COUNT_SP) }
        ?.let { fitting -> text("$count", fitting, bold = true) { it.fg } }
    if (!withLabel) return number(maxWidth)
    val label = text(todayLabel, LABEL_SP) { it.muted }
    return number(maxWidth - 3f - label.width)?.let { rowOf(it, label, gap = 3f, align = Alignment.Vertical.Bottom) }
        ?: number(maxWidth)
}

private fun Metrics.streakBadge(streak: Int, scale: Float = 1f): Part {
    val content = rowOf(
        text("🔥", LABEL_SP * scale) { it.accent },
        text("${streak}d", BADGE_SP * scale, bold = true) { it.accent },
        gap = 2f,
    )
    return content.framed(extraWidth = 12f, extraHeight = 4f) { badge ->
        Box(
            modifier = GlanceModifier
                .background(ColorProvider(LocalWidgetTheme.current.accent.copy(alpha = 0.18f)))
                .cornerRadius(20.dp)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) { badge() }
    }
}

/** Zmiana ostatnich 7 dni względem 7 dni wcześniej (wyjaśnienie w aplikacji, zakładka Podgląd). */
private fun Metrics.trendRow(trend: Trend, format: TrendFormat, withSuffix: Boolean = false, scale: Float = 1f): Part {
    val color: (WidgetTheme) -> Color = when (trend.direction) {
        TrendDirection.UP -> { theme -> theme.accent }
        TrendDirection.DOWN -> { theme -> theme.down }
        TrendDirection.FLAT -> { theme -> theme.muted }
    }
    val arrow = when (trend.direction) {
        TrendDirection.UP -> "▲"
        TrendDirection.DOWN -> "▼"
        TrendDirection.FLAT -> "▬"
    }
    val change = rowOf(
        text(arrow, LABEL_SP * scale, color = color),
        text(trend.label(format), DELTA_SP * scale, bold = true, color = color),
        gap = 2f,
    )
    if (!withSuffix) return change
    return rowOf(change, text(tr("vs poprz. 7 dni", "vs prev. 7 days"), LABEL_SP * scale) { it.muted }, gap = 3f)
}

/** Siatka kontrybucji narysowana jako bitmapa w dokładnie takim rozmiarze, jaki się mieści. */
private fun Metrics.contributionGrid(
    history: List<DayCommit>,
    today: LocalDate,
    heightDp: Float,
    maxDays: Int,
    fitAllDays: Boolean,
    fixedWeeks: Int = 0,
): Part {
    val layout = computeGridLayout(width, heightDp, maxDays, today, fitAllDays, fixedWeeks)
    val gapPx = max(1, toPx(layout.gapDp))
    val availableW = floor(width * density).toInt()
    val availableH = floor(heightDp * density).toInt()
    val cellFitW = (availableW - (layout.columns - 1) * gapPx) / layout.columns
    val cellFitH = (availableH - (layout.rows - 1) * gapPx) / layout.rows
    val cellPx = min(toPx(layout.cellDp), min(cellFitW, cellFitH)).coerceAtLeast(2)
    val gridWidth = (layout.columns * cellPx + (layout.columns - 1) * gapPx) / density
    val gridHeight = (layout.rows * cellPx + (layout.rows - 1) * gapPx) / density

    return picture(gridWidth, gridHeight) {
        val cells = buildGridCells(today, layout, earliest = history.firstOrNull()?.date)
        val counts = history.asDateMap()
        // Intensywność względem widocznego okresu, nie całej pobranej historii.
        val visibleMax = cells.flatten().maxOfOrNull { date -> date?.let { counts[it] } ?: 0 } ?: 0
        val bitmap = WidgetGraphics.contributionGrid(cells, counts, visibleMax, LocalWidgetTheme.current.heat, cellPx, gapPx)
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = GlanceModifier.size(gridWidth.dp, gridHeight.dp),
        )
    }
}

/** Nagłówek nad siatką. W bardzo niskim widgecie sama siatka, bez nagłówka. */
private fun Metrics.headerAndGrid(header: Part?, grid: (heightDp: Float) -> Part): Part {
    val room = height - SECTION_GAP_DP
    val shown = header?.takeIf { room - it.estimate.height >= MIN_GRID_DP && room - it.height >= MIN_EXACT_GRID_DP }
    val used = if (shown == null) 0f else shown.height + SECTION_GAP_DP
    val body = grid(height - used)
    val size = Extent(max(shown?.width ?: 0f, body.width), used + body.height)
    return Part(size, elements = shown?.elements.orEmpty() + body.elements) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = if (shown != null) Alignment.Horizontal.Start else Alignment.Horizontal.CenterHorizontally,
        ) {
            if (shown != null) {
                shown.draw()
                Spacer(modifier = GlanceModifier.height(SECTION_GAP_DP.dp))
            }
            body.draw()
        }
    }
}

/** Treść na środku widgetu. */
private fun centered(part: Part) = part.framed { content ->
    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

/** Treść wyrównana do lewej i wyśrodkowana w pionie. */
private fun startAligned(vararg parts: Part, gap: Float) = columnOf(*parts, gap = gap).framed { content ->
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically) { content() }
}

// --- Tryby ---

private fun Metrics.statsHeader(s: CommitSummary, format: TrendFormat): Part? {
    val count = todayCount(s.todayCount, if (width >= 220f) 20f else 16f) ?: return null
    val trend = shrinkToWidth { trendRow(s.trend, format, scale = it) }
    val badge = shrinkToWidth { streakBadge(s.streak, scale = it) }
    val comfortable = chooseHeaderLayout(width, count.estimate.width, trend.estimate.width, badge.estimate.width)
    return HeaderLayout.entries.drop(comfortable.ordinal).map { layout ->
        when (layout) {
            HeaderLayout.ONE_ROW -> spaceBetween(rowOf(count, trend, gap = 8f), badge)
            HeaderLayout.TWO_ROWS -> columnOf(spaceBetween(count, badge), trend, gap = ROW_GAP_DP)
            HeaderLayout.THREE_ROWS -> columnOf(count, trend, badge, gap = ROW_GAP_DP)
        }
    }.firstOrNull { it.width <= width }
}

private fun Metrics.heatmap(history: List<DayCommit>, s: CommitSummary, settings: WidgetSettings): Part =
    headerAndGrid(if (settings.minimal) null else statsHeader(s, settings.trendFormat)) { gridHeight ->
        contributionGrid(
            history, s.today, gridHeight,
            maxDays = history.size.coerceAtLeast(7), fitAllDays = false, fixedWeeks = settings.gridWeeks,
        )
    }

private fun Metrics.heatmap30(history: List<DayCommit>, s: CommitSummary, settings: WidgetSettings): Part {
    val title = shrinkToWidth { text(tr("30 DNI", "30 DAYS"), LABEL_SP * it) { theme -> theme.muted } }
    val trend = shrinkToWidth { trendRow(s.trend, settings.trendFormat, scale = it) }
    val oneRow = spaceBetween(title, trend)
    val header = if (oneRow.roomyWidth <= width) oneRow else columnOf(title, trend, gap = ROW_GAP_DP)
    // Pełna historia jako źródło liczników: siatka domyka pełne tygodnie prawdziwymi danymi,
    // zamiast poszarpanej pierwszej kolumny ucinanej dokładnie na 30. dniu.
    return headerAndGrid(if (settings.minimal) null else header) { gridHeight ->
        contributionGrid(history, s.today, gridHeight, maxDays = 30, fitAllDays = true)
    }
}

private fun Metrics.sparkline(rangeHistory: List<DayCommit>, s: CommitSummary, settings: WidgetSettings): Part {
    val countSp = spToFit("${s.todayCount}", if (width >= 220f || height >= 140f) 28f else 22f, width * 0.6f)
    val trend = shrinkToWidth { trendRow(s.trend, settings.trendFormat, scale = it) }
    val room = height - SECTION_GAP_DP - MIN_CHART_DP
    fun count(maxWidth: Float = width, maxHeight: Float = room) =
        todayCount(s.todayCount, countSp, maxWidth, maxHeight, withLabel = !settings.minimal)

    fun chart(chartWidth: Float, maxHeight: Float): Part {
        // Wykres nie wyższy niż ~0,7 szerokości — w wąskim, wysokim widgecie krzywa rozciągnięta
        // na całą wysokość robi się nieczytelnie szpiczasta.
        val chartHeight = wholePx(min(maxHeight, max(chartWidth * 0.7f, 28f)))
        return picture(chartWidth, chartHeight) {
            val accent = LocalWidgetTheme.current.accent
            val bitmap = WidgetGraphics.sparkline(rangeHistory, accent, toPx(chartWidth), toPx(chartHeight), density)
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.size(chartWidth.dp, chartHeight.dp),
            )
        }
    }

    // Pierwszy nagłówek, pod którym zostaje miejsce na czytelny wykres: liczba i zmiana w jednym wierszu,
    // w dwóch, w jednym z mniejszą liczbą, a na końcu sama liczba.
    val header = if (settings.minimal) {
        count()
    } else {
        count()?.let { spaceBetween(it, trend) }?.takeIf { it.roomyWidth <= width }
            ?: count(maxHeight = room - ROW_GAP_DP - trend.height)?.let { columnOf(it, trend, gap = ROW_GAP_DP) }
            ?: count(maxWidth = width - 8f - trend.width)?.let { spaceBetween(it, trend) }
            ?: count()
    }
    if (header != null) return startAligned(header, chart(width, height - header.height - SECTION_GAP_DP), gap = SECTION_GAP_DP)

    // Widget jest za niski na nagłówek, więc liczba stoi obok wykresu.
    val beside = count(maxWidth = width - 8f - MIN_CHART_WIDTH_DP, maxHeight = height)
        ?: return startAligned(chart(width, height), gap = 0f)
    return startAligned(rowOf(beside, chart(width - 8f - beside.width, height), gap = 8f), gap = 0f)
}

private fun Metrics.counter(s: CommitSummary, settings: WidgetSettings): Part {
    val number = s.todayCount.toString()
    fun big(sp: Float) = text(number, sp, bold = true) { it.fg }
    if (settings.minimal) return centered(big(spToFit(number, 64f, width * 0.9f, height)))

    val change = shrinkToWidth { trendRow(s.trend, settings.trendFormat, scale = it) }
    val trend = trendRow(s.trend, settings.trendFormat, withSuffix = true).takeIf { it.roomyWidth <= width } ?: change
    fun label(text: String) = text(text, LABEL_SP) { it.muted }
    val twoLines = columnOf(label(commitsWord(s.todayCount)), label(tr("dzisiaj", "today")), gap = 0f)
    val oneLine = label(todayLabel)

    /** Liczba tak duża, jak pozwala miejsce obok podpisu albo nad nim. Zwraca jej rozmiar w sp i cały układ. */
    fun layout(label: Part?, beside: Boolean, footer: Part?): Pair<Float, Part>? {
        val room = height - if (footer == null) 0f else footer.height + SECTION_GAP_DP
        if (label != null && (label.width > width || label.height > room)) return null
        val sp = when {
            label == null -> spToFit(number, 44f, width, room)
            beside -> spToFit(number, 44f, width - 6f - label.width, room)
            else -> spToFit(number, 44f, width, room - label.height)
        }
        val head = when {
            label == null -> big(sp)
            beside -> rowOf(big(sp), label, gap = 6f, align = Alignment.Vertical.Bottom)
            else -> columnOf(big(sp), label, gap = 0f)
        }
        return sp to if (footer == null) startAligned(head, gap = 0f) else startAligned(head, footer, gap = SECTION_GAP_DP)
    }

    /** Z podanych układów ten z największą liczbą, o ile ma ona co najmniej [least] sp. */
    fun best(least: Float, vararg layouts: Pair<Float, Part>?): Part? =
        layouts.filterNotNull().maxByOrNull { it.first }?.takeIf { it.first >= least }?.second

    // Etykieta obok liczby, jeśli liczba zostaje czytelna (≥ 24sp); w przeciwnym razie pod nią.
    val wide = estimatedSpToFit(number, width - 6f - twoLines.estimate.width) >= 24f
    // Gdy miejsca jest mniej: najpierw krótszy podpis, potem bez podpisu, a na końcu bez zmiany.
    return best(least = 16f, layout(twoLines, beside = wide, trend))
        ?: best(
            least = 12f,
            layout(oneLine, beside = true, trend),
            layout(oneLine, beside = false, trend),
            layout(columnOf(oneLine, trend, gap = 0f), beside = true, footer = null),
            layout(columnOf(oneLine, change, gap = 0f), beside = true, footer = null),
        )
        ?: best(least = 12f, layout(label = null, beside = false, trend))
        ?: best(least = 12f, layout(oneLine, beside = true, footer = null))
        ?: centered(big(spToFit(number, 44f, width, height)))
}

private fun Metrics.goal(s: CommitSummary, settings: WidgetSettings): Part {
    val goal = settings.goal
    fun ring(size: Float): Part {
        val sp = min(size * 0.34f / fontScale, spToFit("${s.todayCount}", 44f, size * 0.6f))
        val number = text("${s.todayCount}", sp, bold = true) { it.fg }
        val circle = picture(size, size) {
            val bitmap = WidgetGraphics.goalRing(s.todayCount, goal, LocalWidgetTheme.current.accent, toPx(size))
            Image(provider = ImageProvider(bitmap), contentDescription = null, modifier = GlanceModifier.size(size.dp))
        }
        return Part(circle.size, elements = circle.elements + number.elements) {
            Box(modifier = GlanceModifier.size(size.dp), contentAlignment = Alignment.Center) {
                circle.draw()
                number.draw()
            }
        }
    }
    if (settings.minimal) return centered(ring(wholePx(min(min(width, height), 96f))))

    val goalTexts = listOf(tr("cel $goal/dzień", "goal $goal/day"), tr("cel $goal", "goal $goal"))
    val streakTexts = listOf(tr("seria ${days(s.streak)}", "${s.streak}-day streak"), days(s.streak), "${s.streak}d").map { "🔥 $it" }
    fun goalLine(text: String, scale: Float = 1f) = text(text, 10f * scale, bold = true) { it.fg }
    fun streakLine(text: String, scale: Float = 1f) = text(text, LABEL_SP * scale) { it.muted }

    /** Najdłuższy napis, który mieści się w szerokości widgetu; w ostateczności najkrótszy mniejszą czcionką. */
    fun longest(texts: List<String>, line: (String, Float) -> Part): Part =
        line(texts.first(), 1f).takeIf { it.roomyWidth <= width }
            ?: texts.drop(1).map { line(it, 1f) }.firstOrNull { it.width <= width }
            ?: shrinkToWidth { line(texts.last(), it) }

    val trend = shrinkToWidth { trendRow(s.trend, settings.trendFormat, scale = it) }
    // Wiersze od najważniejszego: gdy brakuje miejsca, znikają od końca.
    val lines = listOf(longest(goalTexts, ::goalLine), trend, longest(streakTexts, ::streakLine))
    val shortLines = listOf(goalLine(goalTexts.last()), trend, streakLine(streakTexts[1]))

    fun beside(rows: List<Part>, roomy: Boolean = false): Part? {
        val info = columnOf(*rows.toTypedArray(), gap = ROW_GAP_DP)
        val size = wholePx(min(min(height, MAX_RING_DP), width - 8f - if (roomy) info.roomyWidth else info.width))
        if (size < min(36f, wholePx(height)) || info.height > height) return null
        return startAligned(rowOf(ring(size), info, gap = 8f), gap = 0f)
    }

    fun below(rows: List<Part>, ringGap: Float = 6f, rowGap: Float = ROW_GAP_DP): Part? {
        val info = columnOf(*rows.toTypedArray(), gap = rowGap, align = Alignment.Horizontal.CenterHorizontally)
        val size = wholePx(min(min(width, MAX_RING_DP), height - info.height - ringGap))
        if (size < 24f) return null
        return centered(columnOf(ring(size), info, gap = ringGap, align = Alignment.Horizontal.CenterHorizontally))
    }

    for (count in lines.size downTo 1) {
        val shown = lines.take(count)
        val layout = beside(shown, roomy = true) ?: below(shown) ?: beside(shown) ?: beside(shortLines.take(count))
            ?: below(shown, ringGap = 3f, rowGap = 0f)
        if (layout != null) return layout
    }
    return centered(ring(wholePx(min(min(width, height), MAX_RING_DP))))
}
