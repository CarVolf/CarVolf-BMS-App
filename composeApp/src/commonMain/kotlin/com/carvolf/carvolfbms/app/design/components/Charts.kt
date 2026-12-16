package com.carvolf.carvolfbms.app.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.app.design.theme.CarVolfColors
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.Tone
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.colors
import com.carvolf.carvolfbms.app.design.theme.tabular

/*
 * Charts in the web's chart colours: series in order blue, green, amber, brand red, grey (`chart1`…`chart5`),
 * earlier periods in `chartMuted` beside the highlighted current one. Bars grow in once (staggered). Every chart
 * takes a [contentDescription] that says what it shows in words, because TalkBack can't read a drawing.
 */

/** Charts growing in on first show, in ms; bars are staggered by [CHART_STAGGER_MS] each after [CHART_DELAY_MS]. */
private const val CHART_MS = 900
private const val CHART_DELAY_MS = 80
private const val CHART_STAGGER_MS = 60

/** A bar that follows a new value ([Meter]). */
private const val METER_MS = 200

/** Chart entrances (the web's --ease-emphasized). */
private val EaseEmphasized = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

/** Default height of the plot area of [BarChart] and [LineChart]. */
private val ChartHeight = 140.dp

/** Side of a [ChartLegend] swatch. */
private val LegendSwatch = 10.dp

/** The colour of chart series [index] (0-based), cycling after five. */
fun CarVolfColors.series(index: Int): Color = when (index % 5) {
    0 -> chart1
    1 -> chart2
    2 -> chart3
    3 -> chart4
    else -> chart5
}

/**
 * One slice of a [DonutChart]: a label and its share (any unit; slices are drawn relative to the total).
 * [color] overrides the series colour (a status chart), [legendValue] the legend's percentage (a count).
 */
data class ChartSegment(val label: String, val value: Float, val color: Color? = null, val legendValue: String? = null)

/**
 * Vertical bars with a label under each. [highlight] (default: the last, the current period) is drawn in `chart1`,
 * the rest in `chartMuted`; pass -1 to draw every bar in `chart1`.
 */
@Composable
fun BarChart(
    values: List<Float>,
    labels: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    highlight: Int = values.lastIndex,
    height: Dp = ChartHeight,
) {
    val cv = MaterialTheme.carVolf
    val max = (values.maxOrNull() ?: 1f).coerceAtLeast(0.0001f)
    val shape = MaterialTheme.shapes.extraSmall.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
    Column(
        modifier.fillMaxWidth().clearAndSetSemantics { this.contentDescription = contentDescription },
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.Bottom) {
            values.forEachIndexed { i, v ->
                val grow = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    grow.animateTo(1f, tween(CHART_MS, delayMillis = CHART_DELAY_MS + i * CHART_STAGGER_MS, easing = EaseEmphasized))
                }
                val fill = if (highlight < 0 || i == highlight) cv.chart1 else cv.chartMuted
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight(((v / max).coerceIn(0.02f, 1f)) * grow.value).background(fill, shape))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            labels.forEach {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** A single series over time in series colour [series], with a light fill under the line and labels spread below. */
@Composable
fun LineChart(
    values: List<Float>,
    labels: List<String>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    series: Int = 0,
    height: Dp = ChartHeight,
) {
    val line = MaterialTheme.carVolf.series(series)
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(CHART_MS, delayMillis = CHART_DELAY_MS, easing = EaseEmphasized)) }
    Column(
        modifier.fillMaxWidth().clearAndSetSemantics { this.contentDescription = contentDescription },
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            if (values.size < 2) return@Canvas
            val max = values.max()
            val min = values.min().coerceAtMost(max - 0.0001f)
            val stepX = size.width / (values.size - 1)
            fun y(v: Float) = size.height - (v - min) / (max - min) * size.height * 0.85f - size.height * 0.05f
            val path = Path()
            values.forEachIndexed { i, v -> if (i == 0) path.moveTo(0f, y(v)) else path.lineTo(i * stepX, y(v)) }
            val area = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            val shown = size.width * reveal.value
            drawContext.canvas.save()
            drawContext.canvas.clipRect(0f, 0f, shown, size.height)
            drawPath(area, line.copy(alpha = 0.10f))
            drawPath(path, line, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            drawContext.canvas.restore()
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

/**
 * Shares of a whole as a ring with a [ChartLegend] beside it ("Paid 62%"). [center] is an optional figure in the
 * ring, such as the total. Slices take the series colours in order unless a segment brings its own.
 */
@Composable
fun DonutChart(
    segments: List<ChartSegment>,
    contentDescription: String,
    modifier: Modifier = Modifier,
    center: String? = null,
    size: Dp = 120.dp,
) {
    val cv = MaterialTheme.carVolf
    val track = MaterialTheme.colorScheme.surfaceVariant
    val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(CHART_MS, delayMillis = CHART_DELAY_MS, easing = EaseEmphasized)) }
    Row(
        modifier.clearAndSetSemantics { this.contentDescription = contentDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.minDimension * 0.16f
                val arc = Size(this.size.width - w, this.size.height - w)
                drawArc(track, 0f, 360f, false, Offset(w / 2, w / 2), arc, style = Stroke(w))
                var start = -90f
                segments.forEachIndexed { i, s ->
                    val angle = 360f * s.value / total * sweep.value
                    drawArc(s.color ?: cv.series(i), start, (angle - 2f).coerceAtLeast(0f), false, Offset(w / 2, w / 2), arc, style = Stroke(w))
                    start += angle
                }
            }
            if (center != null) {
                Text(center, style = MaterialTheme.typography.titleMedium.tabular(), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            segments.forEachIndexed { i, s ->
                ChartLegend(s.label, s.color ?: cv.series(i), s.legendValue ?: "${(s.value / total * 100).toInt()}%")
            }
        }
    }
}

/** One value as a ring ([progress] 0..1) with the percentage, or [label], in the middle; [tone] colours the arc. */
@Composable
fun ProgressRing(
    progress: Float,
    contentDescription: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    tone: Tone? = null,
    size: Dp = 80.dp,
) {
    val p = progress.coerceIn(0f, 1f)
    val ink = tone?.colors?.color ?: MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(p) { sweep.animateTo(p, tween(CHART_MS, easing = EaseEmphasized)) }
    Box(modifier.size(size).clearAndSetSemantics { this.contentDescription = contentDescription }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.minDimension * 0.12f
            val arc = Size(this.size.width - w, this.size.height - w)
            drawArc(track, 0f, 360f, false, Offset(w / 2, w / 2), arc, style = Stroke(w))
            drawArc(ink, -90f, 360f * sweep.value, false, Offset(w / 2, w / 2), arc, style = Stroke(w, cap = StrokeCap.Butt))
        }
        Text(label ?: "${(p * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

/** A labelled share as a bar, for ranked lists ("Engine oil · 72%"). [progress] is 0..1; [tone] colours the bar. */
@Composable
fun Meter(label: String, value: String, progress: Float, modifier: Modifier = Modifier, tone: Tone? = null) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(METER_MS), label = "meter")
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(value, style = MaterialTheme.typography.bodyMedium.tabular(), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxWidth().semantics { this.contentDescription = "$label, $value" },
            color = tone?.colors?.color ?: MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

/** A legend entry: swatch in [color], [label] and an optional [value]. */
@Composable
fun ChartLegend(label: String, color: Color, value: String? = null, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(Modifier.size(LegendSwatch).background(color, MaterialTheme.shapes.extraSmall))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodySmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
