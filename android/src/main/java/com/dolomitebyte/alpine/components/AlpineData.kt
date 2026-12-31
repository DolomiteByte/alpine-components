package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMoodScale
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class AlpineDayStatus { Complete, Partial, Missed, Pending, Future }

data class AlpineDayMark(
    val label: String,
    val status: AlpineDayStatus,
    val isToday: Boolean = false,
)

/** Compact 7 day status strip. */
@Composable
fun WeekStatusRow(
    days: List<AlpineDayMark>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    onDayClick: ((Int) -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.take(7).forEachIndexed { index, day ->
            val fill = when (day.status) {
                AlpineDayStatus.Complete -> colors.success.fg
                AlpineDayStatus.Partial -> colors.warning.fg
                AlpineDayStatus.Missed -> colors.error.fg
                AlpineDayStatus.Pending -> colors.surfaceElevated
                AlpineDayStatus.Future -> colors.surfaceSubtle
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(enabled = onDayClick != null) { onDayClick?.invoke(index) },
            ) {
                AlpineText(day.label, AlpineTypography.Default.caption, color = colors.textMuted)
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(fill)
                        .then(if (day.isToday) Modifier.border(2.dp, colors.accent.focus, CircleShape) else Modifier),
                )
            }
        }
    }
}

/** Month grid with previous and next controls. */
@Composable
fun MonthStatusGrid(
    year: Int,
    month: Int,
    modifier: Modifier = Modifier,
    selectedDay: Int? = null,
    marks: Map<Int, AlpineDayStatus> = emptyMap(),
    darkTheme: Boolean = alpineDarkTheme(),
    onSelectDay: (Int) -> Unit = {},
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val days = alpineMonthDayCount(year, month)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AlpineIconButton(onPreviousMonth, "Previous month", darkTheme = darkTheme) { AlpineBackIcon(it) }
            AlpineText(
                "$year.$month",
                AlpineTypography.Default.titleMedium.withTabularNumbers(),
                Modifier.weight(1f),
                colors.textPrimary,
            )
            AlpineIconButton(onNextMonth, "Next month", darkTheme = darkTheme) { AlpineChevron(it) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..days).chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    week.forEach { day ->
                        val selected = day == selectedDay
                        val mark = marks[day]
                        val fill = when {
                            selected -> colors.accent.primary
                            mark == AlpineDayStatus.Complete -> colors.success.bg
                            mark == AlpineDayStatus.Partial -> colors.warning.bg
                            mark == AlpineDayStatus.Missed -> colors.error.bg
                            else -> colors.surface
                        }
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(fill)
                                .border(1.dp, if (selected) colors.accent.focus else colors.hairline, RoundedCornerShape(8.dp))
                                .clickable { onSelectDay(day) },
                            contentAlignment = Alignment.Center,
                        ) {
                            AlpineText(
                                day.toString(),
                                AlpineTypography.Default.caption.withTabularNumbers(),
                                color = if (selected) colors.accent.onPrimary else colors.textPrimary,
                            )
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.size(36.dp)) }
                }
            }
        }
    }
}

/** Generic 0 to 10 scale with value headline and end labels. */
@Composable
fun SymptomScale(
    title: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    valueRange: IntRange = 0..10,
    lowLabel: String = "Low",
    highLabel: String = "High",
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val clamped = alpineScaleValue(value, valueRange)
    AlpineCard(modifier = modifier, darkTheme = darkTheme) {
        AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
        if (!description.isNullOrBlank()) {
            AlpineText(description, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        }
        AlpineText(
            "$clamped / ${valueRange.last}",
            AlpineTypography.Default.headline.withTabularNumbers(),
            color = colors.textPrimary,
        )
        Slider(
            value = clamped.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(valueRange)) },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = (valueRange.last - valueRange.first - 1).coerceAtLeast(0),
            colors = SliderDefaults.colors(
                thumbColor = colors.accent.primary,
                activeTrackColor = colors.accent.primary,
                inactiveTrackColor = colors.surfaceElevated,
            ),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AlpineText(lowLabel, AlpineTypography.Default.caption, color = colors.textMuted)
            AlpineText(highLabel, AlpineTypography.Default.caption, color = colors.textMuted)
        }
    }
}

/** Discrete 1 to 10 tile scale. */
@Composable
fun NumberTileGrid(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    values: IntRange = 1..10,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        values.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { number ->
                    val active = number == selected
                    Box(
                        Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) colors.accent.primary else colors.surface)
                            .border(1.dp, if (active) colors.accent.focus else colors.hairline, RoundedCornerShape(12.dp))
                            .clickable { onSelect(number) },
                        contentAlignment = Alignment.Center,
                    ) {
                        AlpineText(
                            number.toString(),
                            AlpineTypography.Default.labelLarge.withTabularNumbers(),
                            color = if (active) colors.accent.onPrimary else colors.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

/** Multi step progress for wizards and questionnaires. */
@Composable
fun MultiStepProgress(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val total = totalSteps.coerceAtLeast(1)
    val current = currentStep.coerceIn(0, total - 1)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlpineText(
            "Step ${current + 1} of $total",
            AlpineTypography.Default.caption.withTabularNumbers(),
            color = colors.textMuted,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { index ->
                val state = alpineStepState(index, current)
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            when (state) {
                                AlpineStepState.Completed, AlpineStepState.Active -> colors.accent.primary
                                AlpineStepState.Upcoming -> colors.surfaceElevated
                            },
                        ),
                )
            }
        }
    }
}

/** Compact bar sparkline. */
@Composable
fun MiniBarTrend(
    values: List<Long>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val grow = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (reduced) grow.snapTo(1f) else grow.animateTo(1f, tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing))
    }
    val max = (values.maxOrNull() ?: 1L).coerceAtLeast(1L).toFloat()
    Canvas(modifier.height(48.dp).fillMaxWidth()) {
        if (values.isEmpty()) return@Canvas
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (values.size - 1)) / values.size).coerceAtLeast(2f)
        values.forEachIndexed { index, value ->
            val h = ((value / max) * size.height * grow.value).coerceAtLeast(if (grow.value > 0f) 2f else 0f)
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = if (index == values.lastIndex) colors.accent.primary else colors.accent.primaryContainer,
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
            )
        }
    }
}

/** Circular progress ring with a centered value. */
@Composable
fun StepProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    label: String = "",
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val fraction = progress.coerceIn(0f, 1f)
    val sweep = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(reduced) {
        if (reduced) sweep.snapTo(1f)
        else sweep.animateTo(1f, tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing))
    }
    val shownFraction = fraction * sweep.value
    Box(modifier.size(120.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(120.dp)) {
            val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
            drawArc(colors.surfaceElevated, -90f, 360f, false, style = stroke)
            drawArc(colors.accent.primary, -90f, 360f * shownFraction, false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AlpineText(
                "${(fraction * 100).roundToInt()}%",
                AlpineTypography.Default.titleLarge.withTabularNumbers(),
                color = colors.textPrimary,
            )
            if (label.isNotBlank()) AlpineText(label, AlpineTypography.Default.caption, color = colors.textMuted)
        }
    }
}

/** Line chart with a gradient fill. */
@Composable
fun AlpineLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    animateKey: Any? = Unit,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val draw = remember(animateKey) { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(animateKey, reduced) {
        if (reduced) {
            draw.snapTo(1f)
        } else {
            draw.snapTo(0f)
            draw.animateTo(1f, tween(AlpineMotion.ChartDrawMs, easing = AlpineMotion.StandardEasing))
        }
    }
    val progress = draw.value
    Canvas(modifier.fillMaxWidth().height(160.dp)) {
        if (values.size < 2) return@Canvas
        val maxValue = (values.maxOrNull() ?: 1f).coerceAtLeast(0.01f)
        val minValue = values.minOrNull() ?: 0f
        val span = (maxValue - minValue).coerceAtLeast(0.01f)
        val stepX = size.width / (values.size - 1)
        val points = values.mapIndexed { index, value ->
            Offset(index * stepX, size.height - ((value - minValue) / span) * size.height)
        }
        val line = alpineSmoothPath(points)
        val fill = Path().apply {
            addPath(line)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        val areaAlpha = ((progress - 0.7f) / 0.3f).coerceIn(0f, 1f)
        if (areaAlpha > 0f) {
            val bounds = fill.getBounds()
            drawPath(
                fill,
                Brush.verticalGradient(
                    listOf(colors.chartData.copy(alpha = 0.16f), Color.Transparent),
                    startY = bounds.top,
                    endY = bounds.bottom,
                ),
                alpha = areaAlpha,
            )
        }
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (progress >= 1f) {
            drawPath(line, colors.chartData, style = stroke)
            val end = points.last()
            drawCircle(colors.chartData.copy(alpha = 0.18f), 7.dp.toPx(), end)
            drawCircle(colors.chartData, 3.5.dp.toPx(), end)
        } else {
            val measure = PathMeasure()
            measure.setPath(line, false)
            val segment = Path()
            measure.getSegment(0f, measure.length * progress.coerceIn(0f, 1f), segment, true)
            drawPath(segment, colors.chartData, style = stroke)
        }
    }
}

private fun alpineSmoothPath(points: List<Offset>): Path {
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

data class AlpineSleepPhase(
    val label: String,
    val minutes: Int,
    val color: Color? = null,
)

/** Stacked sleep phase timeline. */
@Composable
fun SleepPhaseTimeline(
    phases: List<AlpineSleepPhase>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val total = phases.sumOf { it.minutes }.coerceAtLeast(1)
    val palette = listOf(colors.textMuted, colors.accent.primaryContainer, colors.accent.primary, colors.accent.onPrimaryContainer)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(999.dp)),
        ) {
            phases.forEachIndexed { index, phase ->
                Box(
                    Modifier
                        .weight(phase.minutes.toFloat().coerceAtLeast(0.01f))
                        .height(16.dp)
                        .background(phase.color ?: palette[index % palette.size]),
                )
            }
        }
        ChartLegend(phases.mapIndexed { index, phase -> phase.label to (phase.color ?: palette[index % palette.size]) }, darkTheme = darkTheme)
        AlpineText("$total min", AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textMuted)
    }
}

data class AlpineMoodCount(val level: Int, val count: Int)

/** Mood distribution using the calm blue scale. Never uses red. */
@Composable
fun MoodDistribution(
    counts: List<AlpineMoodCount>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val scale = AlpineMoodScale.of(darkTheme)
    val total = counts.sumOf { it.count }.coerceAtLeast(1)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(999.dp)),
        ) {
            scale.forEach { level ->
                val count = counts.firstOrNull { it.level == level.level }?.count ?: 0
                if (count > 0) {
                    Box(
                        Modifier
                            .weight(count.toFloat())
                            .height(16.dp)
                            .background(level.container),
                    )
                }
            }
        }
        ChartLegend(scale.map { "Level ${it.level}" to it.container }, darkTheme = darkTheme)
        AlpineText("$total", AlpineTypography.Default.caption.withTabularNumbers(), color = colors.textMuted)
    }
}

/** Color legend for charts. */
@Composable
fun ChartLegend(
    items: List<Pair<String, Color>>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                AlpineText(label, AlpineTypography.Default.caption, color = colors.textSecondary, maxLines = 1)
            }
        }
    }
}
