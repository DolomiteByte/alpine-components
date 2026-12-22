package com.dolomitebyte.alpine.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlin.math.roundToInt

enum class AlpineChartRange { Days7, Days30, Days90 }

enum class AlpineChartState { Ready, Loading, Empty }

data class AlpineChartPoint(val label: String, val value: Float)

data class AlpineWeeklyBar(val label: String, val value: Float, val current: Boolean = false)

@Composable
fun AlpineChart(
    title: String,
    value: String,
    points: List<AlpineChartPoint>,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    range: AlpineChartRange = AlpineChartRange.Days30,
    onRangeChange: ((AlpineChartRange) -> Unit)? = null,
    state: AlpineChartState = AlpineChartState.Ready,
    darkTheme: Boolean = isSystemInDarkTheme(),
    bars: List<AlpineWeeklyBar> = emptyList(),
) {
    val colors = alpineColors(darkTheme)
    var scrubIndex by remember { mutableIntStateOf(-1) }
    var draw by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(points, range, state) {
        draw = 0f
        draw = 1f
        scrubIndex = -1
    }
    val drawProgress by animateFloatAsState(
        targetValue = if (state == AlpineChartState.Ready) draw else 0f,
        animationSpec = tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing),
        label = "chart draw",
    )
    Column(
        modifier = modifier.fillMaxWidth().alpineFlatTile(colors).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineText(title, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        val shown = if (scrubIndex in points.indices) points[scrubIndex].value.roundToInt().toString() else value
        AlpineText(shown, AlpineTypography.Default.headline.withTabularNumbers(), color = colors.textPrimary)
        if (!supportingText.isNullOrBlank() && scrubIndex < 0) {
            AlpineText(supportingText, AlpineTypography.Default.caption, color = colors.success.fg)
        }
        when (state) {
            AlpineChartState.Loading -> {
                AlpineSkeleton(Modifier.fillMaxWidth().height(120.dp), darkTheme = darkTheme, radius = 6.dp)
            }
            AlpineChartState.Empty -> AlpineEmptyChart("Noch keine Daten fuer diesen Zeitraum", darkTheme = darkTheme)
            AlpineChartState.Ready -> {
                if (bars.isNotEmpty()) {
                    AlpineWeeklyBars(bars, darkTheme)
                } else {
                    AlpineChartCanvas(
                        points = points,
                        progress = drawProgress,
                        scrubIndex = scrubIndex,
                        darkTheme = darkTheme,
                        onScrub = { scrubIndex = it },
                    )
                }
            }
        }
        if (onRangeChange != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    AlpineChartRange.Days7 to "7T",
                    AlpineChartRange.Days30 to "30T",
                    AlpineChartRange.Days90 to "90T",
                ).forEach { (item, label) ->
                    val selected = item == range
                    Box(
                        Modifier
                            .background(
                                if (selected) colors.accent.primary else colors.surfaceElevated,
                                RoundedCornerShape(999.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .pointerInput(item) { detectTapGestures { onRangeChange(item) } },
                    ) {
                        AlpineText(
                            label,
                            AlpineTypography.Default.caption,
                            color = if (selected) colors.accent.onPrimary else colors.textSecondary,
                        )
                    }
                }
            }
        }
        if (scrubIndex in points.indices) {
            Box(
                Modifier
                    .alpineL3Surface(colors, RoundedCornerShape(12.dp), fill = colors.sheetSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                AlpineText(
                    "${points[scrubIndex].label}  ${points[scrubIndex].value.roundToInt()}",
                    AlpineTypography.Default.caption.withTabularNumbers(),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun AlpineChartCanvas(
    points: List<AlpineChartPoint>,
    progress: Float,
    scrubIndex: Int,
    darkTheme: Boolean,
    onScrub: (Int) -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(140.dp)
            .pointerInput(points) {
                detectTapGestures { offset ->
                    if (points.size < 2) return@detectTapGestures
                    val step = size.width / (points.size - 1).coerceAtLeast(1)
                    onScrub((offset.x / step).roundToInt().coerceIn(0, points.lastIndex))
                }
            },
    ) {
        if (points.size < 2) return@Canvas
        val max = (points.maxOf { it.value }).coerceAtLeast(0.01f)
        val min = points.minOf { it.value }
        val span = (max - min).coerceAtLeast(0.01f)
        val stepX = size.width / (points.size - 1)
        val mapped = points.mapIndexed { index, point ->
            Offset(index * stepX, size.height - ((point.value - min) / span) * size.height)
        }
        val path = catmullRom(mapped)
        val measure = androidx.compose.ui.graphics.PathMeasure()
        measure.setPath(path, false)
        val drawn = Path()
        measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), drawn, true)
        val fill = Path().apply {
            addPath(drawn)
            if (mapped.isNotEmpty()) {
                lineTo(mapped.last().x * progress, size.height)
                lineTo(mapped.first().x, size.height)
                close()
            }
        }
        drawPath(
            fill,
            Brush.verticalGradient(
                listOf(colors.chartData.copy(alpha = 0.16f * ((progress - 0.7f) / 0.3f).coerceIn(0f, 1f)), Color.Transparent),
            ),
        )
        drawPath(drawn, colors.chartData, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        if (progress >= 1f) {
            val end = mapped.last()
            drawCircle(colors.chartData.copy(alpha = 0.18f), 7.dp.toPx(), end)
            drawCircle(colors.chartData, 3.5.dp.toPx(), end)
        }
        if (scrubIndex in mapped.indices) {
            val point = mapped[scrubIndex]
            drawLine(colors.chartData.copy(alpha = 0.55f), Offset(point.x, 0f), Offset(point.x, size.height), 1.dp.toPx())
            drawCircle(colors.canvas, 5.5.dp.toPx(), point)
            drawCircle(colors.chartData, 5.5.dp.toPx(), point, style = Stroke(2.5.dp.toPx()))
        }
    }
}

@Composable
private fun AlpineWeeklyBars(bars: List<AlpineWeeklyBar>, darkTheme: Boolean) {
    val colors = alpineColors(darkTheme)
    val max = (bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    var grown by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(bars) { grown = 1f }
    val progress by animateFloatAsState(grown, tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing), label = "bars")
    Row(
        Modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        bars.forEach { bar ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                AlpineText(bar.value.roundToInt().toString(), AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textPrimary)
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height((84.dp * (bar.value / max) * progress).coerceAtLeast(2.dp))
                        .background(
                            if (bar.current) colors.chartData else colors.chartDataMuted,
                            RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp),
                        ),
                )
                Spacer(Modifier.height(6.dp))
                AlpineText(bar.label, AlpineTypography.Default.caption, color = colors.textMuted)
            }
        }
    }
}

private fun catmullRom(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (i in 0 until points.lastIndex) {
        val p0 = points[(i - 1).coerceAtLeast(0)]
        val p1 = points[i]
        val p2 = points[i + 1]
        val p3 = points[(i + 2).coerceAtMost(points.lastIndex)]
        val c1 = Offset(p1.x + (p2.x - p0.x) / 6f, p1.y + (p2.y - p0.y) / 6f)
        val c2 = Offset(p2.x - (p3.x - p1.x) / 6f, p2.y - (p3.y - p1.y) / 6f)
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
    }
    return path
}
