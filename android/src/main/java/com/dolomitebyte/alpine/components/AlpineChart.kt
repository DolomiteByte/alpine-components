package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import kotlin.math.max
import kotlin.math.min
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlin.math.roundToInt

enum class AlpineChartRange { Days7, Days30, Days90, Year }

enum class AlpineChartState { Ready, Loading, Empty }

data class AlpineChartPoint(val label: String, val value: Float)

data class AlpineWeeklyBar(val label: String, val value: Float, val current: Boolean = false)

data class AlpineStackedStatusSegment(val value: Float, val color: Color, val label: String = "")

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
    darkTheme: Boolean = alpineDarkTheme(),
    bars: List<AlpineWeeklyBar> = emptyList(),
    animateKey: Any? = range,
    countUp: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    var scrubIndex by remember { mutableIntStateOf(-1) }
    val draw = remember(animateKey) { Animatable(if (reduced) 1f else 0f) }
    var selectedBar by remember { mutableIntStateOf(bars.indexOfFirst { it.current }.coerceAtLeast(-1)) }
    LaunchedEffect(animateKey, reduced) {
        scrubIndex = -1
        if (reduced) {
            draw.snapTo(1f)
        } else {
            draw.snapTo(0f)
            draw.animateTo(1f, tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing))
        }
    }
    LaunchedEffect(points, state) { scrubIndex = -1 }
    val drawProgress = draw.value
    Column(
        modifier = modifier.fillMaxWidth().alpineFlatTile(colors).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineText(title, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        val shown = if (scrubIndex in points.indices) points[scrubIndex].value.roundToInt().toString() else value
        if (scrubIndex in points.indices) {
            AlpineText(shown, AlpineTypography.Default.headline.withTabularNumbers(), color = colors.textPrimary)
        } else {
            AlpineCountUp(
                value = value,
                size = AlpineCountUpSize.Hero,
                darkTheme = darkTheme,
                countUp = countUp,
                style = AlpineTypography.Default.headline,
            )
        }
        if (!supportingText.isNullOrBlank() && scrubIndex < 0) {
            AlpineText(supportingText, AlpineTypography.Default.caption, color = colors.success.fg)
        }
        when (state) {
            AlpineChartState.Loading -> {
                AlpineSkeleton(Modifier.fillMaxWidth().height(168.dp), darkTheme = darkTheme, radius = 6.dp)
            }
            AlpineChartState.Empty -> AlpineEmptyChart("Noch keine Daten für diesen Zeitraum", darkTheme = darkTheme)
            AlpineChartState.Ready -> {
                val snapshots = remember { mutableMapOf<Any?, Pair<List<AlpineChartPoint>, List<AlpineWeeklyBar>>>() }
                snapshots[animateKey] = points to bars
                Crossfade(
                    targetState = animateKey,
                    animationSpec = tween(if (reduced) 0 else AlpineMotion.ChartCrossfadeMs),
                    label = "chart period",
                ) { key ->
                    val (shownPoints, shownBars) = snapshots[key] ?: (points to bars)
                    if (shownBars.isNotEmpty()) {
                        AlpineWeeklyBars(shownBars, darkTheme, selectedBar) { index ->
                            selectedBar = index
                            haptics.tick()
                        }
                    } else {
                        AlpineChartCanvas(
                            points = shownPoints,
                            progress = drawProgress,
                            scrubIndex = scrubIndex,
                            darkTheme = darkTheme,
                            onScrub = {
                                if (it != scrubIndex) haptics.longPress()
                                scrubIndex = it
                            },
                        )
                    }
                }
            }
        }
        if (onRangeChange != null) {
            val ranges = listOf(
                AlpineChartRange.Days7 to "7T",
                AlpineChartRange.Days30 to "30T",
                AlpineChartRange.Days90 to "90T",
                AlpineChartRange.Year to "Jahr",
            )
            AlpinePeriodPicker(
                items = ranges.map { it.second },
                selectedIndex = ranges.indexOfFirst { it.first == range }.coerceAtLeast(0),
                onSelected = { index -> onRangeChange(ranges[index].first) },
                darkTheme = darkTheme,
            )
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
fun AlpineStackedStatusBar(
    segments: List<AlpineStackedStatusSegment>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.01f)
    Row(
        modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(colors.surfaceElevated, RoundedCornerShape(999.dp)),
    ) {
        segments.forEach { segment ->
            Box(
                Modifier
                    .weight((segment.value / total).coerceAtLeast(0.01f))
                    .height(6.dp)
                    .background(segment.color, RoundedCornerShape(999.dp)),
            )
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
    val latestScrub by rememberUpdatedState(onScrub)
    fun indexFor(x: Float, width: Float): Int {
        if (points.size < 2) return 0
        val step = width / (points.size - 1).coerceAtLeast(1)
        return (x / step).roundToInt().coerceIn(0, points.lastIndex)
    }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(168.dp)
            .pointerInput(points) {
                detectTapGestures { offset ->
                    latestScrub(indexFor(offset.x, size.width.toFloat()))
                }
            }
            .pointerInput(points) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { offset -> latestScrub(indexFor(offset.x, size.width.toFloat())) },
                    onDrag = { change, _ ->
                        change.consume()
                        latestScrub(indexFor(change.position.x, size.width.toFloat()))
                    },
                )
            },
    ) {
        drawLine(colors.hairline, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
        if (points.size < 2) return@Canvas
        val max = (points.maxOf { it.value }).coerceAtLeast(0.01f)
        val min = points.minOf { it.value }
        val span = (max - min).coerceAtLeast(0.01f)
        val stepX = size.width / (points.size - 1)
        val mapped = points.mapIndexed { index, point ->
            Offset(index * stepX, size.height - ((point.value - min) / span) * (size.height - 1.dp.toPx()))
        }
        val path = catmullRom(mapped)
        val p = progress.coerceIn(0f, 1f)
        val area = Path().apply {
            addPath(path)
            lineTo(mapped.last().x, size.height)
            lineTo(mapped.first().x, size.height)
            close()
        }
        val areaAlpha = ((p - 0.7f) / 0.3f).coerceIn(0f, 1f)
        if (areaAlpha > 0f) {
            val bounds = area.getBounds()
            drawPath(
                area,
                Brush.verticalGradient(
                    listOf(colors.chartData.copy(alpha = 0.16f), Color.Transparent),
                    startY = bounds.top,
                    endY = bounds.bottom,
                ),
                alpha = areaAlpha,
            )
        }
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val drawn = if (p >= 1f) path else {
            val measure = PathMeasure()
            measure.setPath(path, false)
            Path().also { measure.getSegment(0f, measure.length * p, it, true) }
        }
        if (scrubIndex in mapped.indices) {
            val split = mapped[scrubIndex].x
            clipRect(right = split) {
                drawPath(path, colors.chartData, style = stroke)
            }
            clipRect(left = split) {
                drawPath(path, colors.chartData.copy(alpha = 0.35f), style = stroke)
            }
        } else {
            drawPath(drawn, colors.chartData, style = stroke)
        }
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
private fun AlpineWeeklyBars(
    bars: List<AlpineWeeklyBar>,
    darkTheme: Boolean,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val max = (bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    var grown by remember { mutableFloatStateOf(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) { grown = 1f }
    val progress by animateFloatAsState(
        grown,
        tween(if (reduced) 0 else AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing),
        label = "bars",
    )
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 136.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            bars.forEachIndexed { index, bar ->
                val selected = index == selectedIndex || (selectedIndex < 0 && bar.current)
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AlpineText(bar.value.roundToInt().toString(), AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height((84.dp * (bar.value / max) * progress).coerceAtLeast(2.dp))
                            .background(
                                if (selected) colors.chartData else colors.chartDataMuted,
                                RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp),
                            ),
                    )
                    Spacer(Modifier.height(6.dp))
                    AlpineText(bar.label, AlpineTypography.Default.caption, color = colors.textMuted)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderStrong))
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
        val lo = min(p1.y, p2.y)
        val hi = max(p1.y, p2.y)
        val c1 = Offset(p1.x + (p2.x - p0.x) / 6f, (p1.y + (p2.y - p0.y) / 6f).coerceIn(lo, hi))
        val c2 = Offset(p2.x - (p3.x - p1.x) / 6f, (p2.y - (p3.y - p1.y) / 6f).coerceIn(lo, hi))
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
    }
    return path
}
