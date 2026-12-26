package com.commitpulse.app.widget

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.commitpulse.app.data.estimateTextWidthDp
import com.commitpulse.app.data.lineHeightDp
import com.commitpulse.app.ui.theme.WidgetColors
import com.commitpulse.app.ui.theme.WidgetTheme
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

internal val LocalWidgetTheme = staticCompositionLocalOf {
    WidgetTheme(
        WidgetColors.fg, WidgetColors.muted, WidgetColors.surface, WidgetColors.deep,
        WidgetColors.trendUp, emptyList(), WidgetColors.trendDown,
    )
}

/** Miejsce zajmowane na ekranie (dp). */
internal data class Extent(val width: Float, val height: Float)

private fun List<Extent>.sideBySide(gap: Float) = Extent(map { it.width }.sum() + gap * (size - 1), maxOf { it.height })

private fun List<Extent>.stacked(gap: Float) = Extent(maxOf { it.width }, map { it.height }.sum() + gap * (size - 1))

/** Mierzy jedną linię tekstu. Osobny interfejs, żeby układ dało się sprawdzić w testach bez Androida. */
internal fun interface TextRuler {
    fun measure(text: String, sp: Float, bold: Boolean): Extent
}

/**
 * Launcher rysuje teksty widgetu krojem systemu, a wysokość wiersza zależy od kroju: 1,33 wielkości czcionki
 * dla Roboto, ale prawie 1,5 dla Google Sans na Pixelach. Dlatego mierzymy taki sam TextView, zamiast zgadywać.
 */
internal class SystemTextRuler(context: Context) : TextRuler {
    private val view = TextView(ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault)).apply {
        // Bez parametrów układu TextView nie pozwala zmienić już zmierzonego tekstu.
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        maxLines = 1
    }
    private val regularFont = view.typeface
    private val boldFont = Typeface.create(regularFont, Typeface.BOLD)
    private val density = context.resources.displayMetrics.density
    private val measured = HashMap<Triple<String, Float, Boolean>, Extent>()

    override fun measure(text: String, sp: Float, bold: Boolean): Extent = measured.getOrPut(Triple(text, sp, bold)) {
        view.typeface = if (bold) boldFont else regularFont
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        view.text = text
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        Extent(view.measuredWidth / density, view.measuredHeight / density)
    }
}

/**
 * Wielkość czcionki w dół do 1/64 sp. Launcher dostaje ją jako liczbę stałoprzecinkową i taką wartość rysuje bez
 * zaokrąglania, więc mierzymy dokładnie to, co będzie widać. Krojom o stałej szerokości znaku wystarcza różnica
 * między 5,9999995 a 6 sp, żeby każdy znak był o piksel szerszy.
 */
private fun drawnSp(sp: Float): Float = floor(sp * 64) / 64

/** Napis albo rysunek ([text] jest wtedy pusty) i jego rozmiar. */
internal data class Element(val text: String, val size: Extent)

/**
 * Fragment treści razem z miejscem, jakie zajmie: [size]. Rozmiar i rysowanie powstają razem, więc układ nie może
 * się rozminąć z tym, co widać. [estimate] to przybliżenie, według którego wybieramy między wygodnymi układami;
 * czy treść się zmieści, rozstrzyga zawsze [size]. [elements] to wszystko, co fragment pokazuje, w kolejności czytania.
 */
internal class Part(
    val size: Extent,
    val estimate: Extent = size,
    val elements: List<Element>,
    val draw: @Composable () -> Unit,
) {
    val width: Float get() = size.width
    val height: Float get() = size.height

    /** Szerokość, przy której fragment i się mieści, i nie jest ściśnięty. */
    val roomyWidth: Float get() = max(size.width, estimate.width)

    /** Ten sam fragment w ramce, która dodaje [extraWidth] i [extraHeight]. */
    fun framed(
        extraWidth: Float = 0f,
        extraHeight: Float = 0f,
        frame: @Composable (content: @Composable () -> Unit) -> Unit,
    ) = Part(
        Extent(size.width + extraWidth, size.height + extraHeight),
        Extent(estimate.width + extraWidth, estimate.height + extraHeight),
        elements,
    ) { frame(draw) }
}

/** Rysunek o podanym rozmiarze. */
internal fun picture(width: Float, height: Float, draw: @Composable () -> Unit): Part {
    val size = Extent(width, height)
    return Part(size, elements = listOf(Element("", size)), draw = draw)
}

/** Fragmenty obok siebie. */
internal fun rowOf(vararg parts: Part, gap: Float, align: Alignment.Vertical = Alignment.Vertical.CenterVertically) =
    Part(parts.map { it.size }.sideBySide(gap), parts.map { it.estimate }.sideBySide(gap), parts.flatMap { it.elements }) {
        Row(verticalAlignment = align) {
            parts.forEachIndexed { i, part ->
                if (i > 0) Spacer(modifier = GlanceModifier.width(gap.dp))
                part.draw()
            }
        }
    }

/** Fragmenty jeden pod drugim. */
internal fun columnOf(vararg parts: Part, gap: Float, align: Alignment.Horizontal = Alignment.Horizontal.Start) =
    Part(parts.map { it.size }.stacked(gap), parts.map { it.estimate }.stacked(gap), parts.flatMap { it.elements }) {
        Column(horizontalAlignment = align) {
            parts.forEachIndexed { i, part ->
                if (i > 0 && gap > 0f) Spacer(modifier = GlanceModifier.height(gap.dp))
                part.draw()
            }
        }
    }

/** Dwa fragmenty przy przeciwnych krawędziach: dwie warstwy Boxa zastępują brak Arrangement.SpaceBetween w Glance. */
internal fun spaceBetween(start: Part, end: Part) = Part(
    size = listOf(start.size, end.size).sideBySide(8f),
    estimate = listOf(start.estimate, end.estimate).sideBySide(8f),
    elements = start.elements + end.elements,
) {
    Box(modifier = GlanceModifier.fillMaxWidth()) {
        Box(modifier = GlanceModifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) { start.draw() }
        Box(modifier = GlanceModifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { end.draw() }
    }
}

/**
 * Wymiary obszaru treści i miara tekstu. Wszystkie decyzje o układzie (ile linii nagłówka, orientacja siatki,
 * rozmiar liczb) zapadają na podstawie tych liczb, żeby przy żadnym rozmiarze widgetu ani ustawieniu czcionki
 * tekst się nie zawijał i nic nie było ucinane.
 */
internal class Metrics(widgetWidth: Dp, widgetHeight: Dp, val fontScale: Float, val density: Float, private val ruler: TextRuler) {
    val padding: Dp = if (widgetWidth < 80.dp || widgetHeight < 80.dp) 6.dp else 10.dp
    val width: Float = (widgetWidth - padding * 2).value.coerceAtLeast(1f)
    val height: Float = (widgetHeight - padding * 2).value.coerceAtLeast(1f)

    fun toPx(dp: Float): Int = (dp * density).roundToInt()

    /** W dół do pełnego piksela, żeby zaokrąglenia nie wypchnęły dolnej krawędzi poza widget. */
    fun wholePx(dp: Float): Float = floor(dp * density) / density

    /** Jedna linia tekstu. */
    fun text(text: String, sp: Float, bold: Boolean = false, color: (WidgetTheme) -> Color): Part {
        val fontSize = drawnSp(sp)
        val size = ruler.measure(text, fontSize, bold)
        val estimate = Extent(estimateTextWidthDp(text, sp, fontScale), lineHeightDp(sp, fontScale))
        return Part(size, estimate, listOf(Element(text, size))) {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = fontSize.sp,
                    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                    color = ColorProvider(color(LocalWidgetTheme.current)),
                ),
                maxLines = 1,
            )
        }
    }

    /** Największa czcionka, ale nie większa niż [cap] sp, przy której pogrubiony [text] mieści się w podanym miejscu. */
    fun spToFit(text: String, cap: Float, maxWidth: Float, maxHeight: Float = Float.MAX_VALUE): Float {
        fun fits(sp: Float) =
            ruler.measure(text, drawnSp(sp), bold = true).let { it.width <= maxWidth && it.height <= maxHeight }
        if (fits(cap)) return cap
        var fitting = 0.5f
        var tooBig = cap
        repeat(8) {
            val sp = (fitting + tooBig) / 2
            if (fits(sp)) fitting = sp else tooBig = sp
        }
        return fitting
    }

    /** Czcionka, przy której [text] mieści się w podanej szerokości według szacunku. */
    fun estimatedSpToFit(text: String, maxWidth: Float): Float = maxWidth / estimateTextWidthDp(text, 1f, fontScale)

    /**
     * Buduje fragment zwykłą czcionką, a gdy jest szerszy niż widget, coraz mniejszą, zamiast kończyć go
     * wielokropkiem. Szacunek zostaje jak dla zwykłej, żeby zmniejszenie nie zmieniało wyboru układu.
     */
    fun shrinkToWidth(build: (scale: Float) -> Part): Part {
        val full = build(1f)
        var part = full
        var scale = 1f
        while (part.width > width && scale > 0.3f) {
            scale -= 0.05f
            part = build(scale)
        }
        return Part(part.size, full.estimate, part.elements, part.draw)
    }
}
