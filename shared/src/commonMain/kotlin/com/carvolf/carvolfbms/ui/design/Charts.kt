package com.carvolf.carvolfbms.ui.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfbms.ui.Cv

/** Ring with a percentage in the middle ("Pie Chart" component). */
@Composable
fun DonutProgress(fraction: Float, color: Color = Cv.colors.primary, size: Dp = 80.dp, label: String? = null) {
    val f = fraction.coerceIn(0f, 1f)
    Box(Modifier.size(size).semantics { contentDescription = "${(f * 100).toInt()} percent" }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.minDimension * 0.12f
            val inset = w / 2
            val arcSize = Size(this.size.width - w, this.size.height - w)
            drawArc(color.copy(alpha = 0.16f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(w))
            drawArc(color, -90f, 360f * f, false, Offset(inset, inset), arcSize, style = Stroke(w, cap = StrokeCap.Round))
        }
        Text(label ?: "${(f * 100).toInt()}%", color = color, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

/** Multi-segment donut with legend to the right. */
@Composable
fun DonutBreakdown(segments: List<Pair<String, Float>>, tones: List<Tone>, center: String? = null, size: Dp = 120.dp) {
    val colors = tones.map { it.color() }
    val total = segments.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = this.size.minDimension * 0.16f
                var start = -90f
                segments.forEachIndexed { i, s ->
                    val sweep = 360f * s.second / total
                    drawArc(colors[i % colors.size], start, sweep - 2f, false, Offset(w / 2, w / 2), Size(this.size.width - w, this.size.height - w), style = Stroke(w))
                    start += sweep
                }
            }
            if (center != null) Text(center, style = MaterialTheme.typography.titleSmall, color = Cv.colors.text)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            segments.forEachIndexed { i, s -> Legend(s.first, colors[i % colors.size], "${(s.second / total * 100).toInt()}%") }
        }
    }
}

@Composable
fun Legend(label: String, color: Color, value: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Caption(label, color = Cv.colors.text)
        if (value != null) Caption(value)
    }
}

/** Vertical bar chart with labels under the bars. [highlight] gets the full colour, others a tint. */
@Composable
fun BarChart(values: List<Float>, labels: List<String>, color: Color = Cv.colors.primary, highlight: Int = -1, height: Dp = 140.dp) {
    val max = (values.maxOrNull() ?: 1f).coerceAtLeast(0.0001f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            values.forEachIndexed { i, v ->
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxWidth().fillMaxHeight((v / max).coerceIn(0.02f, 1f)).clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(if (highlight < 0 || i == highlight) color else color.copy(alpha = 0.3f)),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEach { Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Caption(it, maxLines = 1) } }
        }
    }
}

/** Smooth-ish line chart with a soft fill. */
@Composable
fun LineChart(values: List<Float>, labels: List<String>, color: Color = Cv.colors.primary, height: Dp = 140.dp) {
    val max = (values.maxOrNull() ?: 1f)
    val min = (values.minOrNull() ?: 0f).coerceAtMost(max - 0.0001f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(height)) {
            if (values.size < 2) return@Canvas
            val stepX = size.width / (values.size - 1)
            fun y(v: Float) = size.height - (v - min) / (max - min) * size.height * 0.85f - size.height * 0.05f
            val line = Path()
            values.forEachIndexed { i, v -> if (i == 0) line.moveTo(0f, y(v)) else line.lineTo(i * stepX, y(v)) }
            val fill = Path().apply { addPath(line); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
            drawPath(fill, color.copy(alpha = 0.10f))
            drawPath(line, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            values.forEachIndexed { i, v -> drawCircle(color, 3.5.dp.toPx(), Offset(i * stepX, y(v))) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { labels.forEach { Caption(it) } }
    }
}

/** Labelled horizontal bar (top lists: "Engine oil 72%"). */
@Composable
fun HBar(label: String, value: String, fraction: Float, color: Color = Cv.colors.primary) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Body(label, Modifier.weight(1f), maxLines = 1)
            Body(value, weight = FontWeight.SemiBold)
        }
        ProgressBar(fraction, color, height = 8.dp)
    }
}
