package com.commitpulse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.commitpulse.app.data.DayCommit
import com.commitpulse.app.data.WidgetSettings
import com.commitpulse.app.ui.theme.WidgetColors

/** Wymiary typowego widgetu na ekranie głównym (zmierzone na telefonie z siatką 5 kolumn). */
val WIDGET_1X1 = 61.dp to 80.dp
val WIDGET_1X2 = 61.dp to 172.dp
val WIDGET_2X1 = 150.dp to 80.dp

private val wallpaper = Brush.linearGradient(listOf(WidgetColors.bgGradientTop, WidgetColors.bgGradientDark2))

private val SHOWCASE_GAP = 20.dp
private val SHOWCASE_WIDTH = WIDGET_1X1.first + WIDGET_1X2.first + WIDGET_2X1.first + SHOWCASE_GAP * 2

/**
 * Widget na żywo w trzech rozmiarach, na tle imitującym tapetę. Na ekranach węższych niż 384 dp wszystkie
 * trzy maleją tak samo. Bez tego ostatni dostawał resztę szerokości i ucinał najnowsze tygodnie.
 */
@Composable
fun WidgetShowcase(settings: WidgetSettings, history: List<DayCommit>) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(wallpaper)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        val scale = (maxWidth / SHOWCASE_WIDTH).coerceAtMost(1f)
        Row(horizontalArrangement = Arrangement.spacedBy(SHOWCASE_GAP * scale), verticalAlignment = Alignment.Top) {
            Captioned("1×1") { ScaledWidget(settings, history, WIDGET_1X1, scale) }
            Captioned("1×2") { ScaledWidget(settings, history, WIDGET_1X2, scale) }
            Captioned("2×1") { ScaledWidget(settings, history, WIDGET_2X1, scale) }
        }
    }
}

@Composable
private fun Captioned(caption: String, content: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        content()
        Text(caption, fontSize = 11.sp, color = WidgetColors.fg.copy(alpha = 0.7f))
    }
}

/** Miniatura widgetu 2×1. */
@Composable
fun WidgetThumbnail(settings: WidgetSettings, history: List<DayCommit>, scale: Float = 0.5f) {
    ScaledWidget(settings, history, WIDGET_2X1, scale, Modifier.clip(RoundedCornerShape(10.dp)).background(wallpaper))
}

/** Widget narysowany w pełnym rozmiarze i dopiero potem pomniejszony, żeby układ był prawdziwy. */
@Composable
private fun ScaledWidget(
    settings: WidgetSettings,
    history: List<DayCommit>,
    size: Pair<Dp, Dp>,
    scale: Float,
    modifier: Modifier = Modifier,
) {
    val (w, h) = size
    Box(modifier = modifier.size(w * scale, h * scale), contentAlignment = Alignment.Center) {
        LiveWidgetPreview(
            settings, history, w, h,
            modifier = Modifier.requiredSize(w, h).graphicsLayer { scaleX = scale; scaleY = scale },
        )
    }
}
