package com.dolomitebyte.alpine.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AlpineCountUpSize { Hero, Kpi, Row }

/**
 * Count-up progress for DB Metrics numbers. Runs once on first appearance:
 * 150 ms delay, then 900 ms easeOutQuart. Later value changes snap to the end.
 * Reduced motion shows the end immediately.
 */
@Composable
fun rememberAlpineCountUpProgress(
    value: Any?,
    countUp: Boolean = true,
): Float {
    val reduced = rememberAlpineReducedMotion()
    val anim = remember { Animatable(if (countUp && !reduced) 0f else 1f) }
    LaunchedEffect(value, countUp, reduced) {
        if (countUp && !reduced && anim.value < 1f) {
            delay(AlpineMotion.CountUpDelayMs.toLong())
            anim.animateTo(1f, tween(AlpineMotion.CountUpMs, easing = AlpineMotion.CountUpEasing))
        } else {
            anim.snapTo(1f)
        }
    }
    return anim.value
}

/**
 * AlpineCountUp (Figma 147:139). Space Grotesk tabular figures.
 * Hero 52/56, KPI 24/28, Row 16/20. Counts up on first appearance only.
 */
@Composable
fun AlpineCountUp(
    value: String,
    modifier: Modifier = Modifier,
    size: AlpineCountUpSize = AlpineCountUpSize.Hero,
    darkTheme: Boolean = alpineDarkTheme(),
    countUp: Boolean = true,
    style: TextStyle? = null,
    maxLines: Int = 1,
) {
    val colors = alpineColors(darkTheme)
    val progress = rememberAlpineCountUpProgress(value, countUp)
    val shown = if (progress >= 1f) value else alpineCountUpDisplay(value, progress)
    AlpineText(
        text = shown,
        modifier = modifier.semantics { contentDescription = value },
        style = (style ?: alpineCountUpStyle(size)).withTabularNumbers(),
        color = colors.textPrimary,
        maxLines = maxLines,
    )
}

/** Formats [value] times the count-up progress with [format], and exposes the end value to accessibility. */
@Composable
fun AlpineCountUpNumber(
    value: Double,
    format: (Double) -> String,
    modifier: Modifier = Modifier,
    countUp: Boolean = true,
    style: TextStyle = AlpineTypography.Default.heroNumber,
    color: Color = Color.Unspecified,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val progress = rememberAlpineCountUpProgress(value, countUp)
    val shown = if (progress >= 1f) value else value * progress
    val end = format(value)
    AlpineText(
        text = format(shown),
        modifier = modifier.semantics { contentDescription = end },
        style = style.withTabularNumbers(),
        color = if (color == Color.Unspecified) alpineColors(darkTheme).textPrimary else color,
    )
}

/** Fade plus 12 dp rise, 280 ms decelerate, 40 ms stagger, capped at index 8. */
@Composable
fun Modifier.alpineEnter(index: Int): Modifier {
    if (rememberAlpineReducedMotion()) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index.coerceIn(0, 8) * AlpineMotion.ListStaggerMs.toLong())
        progress.animateTo(1f, tween(AlpineMotion.ListEnterMs, easing = AlpineMotion.ListEnterEasing))
    }
    val rise = with(LocalDensity.current) { 12.dp.toPx() }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * rise
    }
}

internal fun alpineCountUpStyle(size: AlpineCountUpSize): TextStyle = when (size) {
    AlpineCountUpSize.Hero -> AlpineTypography.Default.heroNumber
    AlpineCountUpSize.Kpi -> TextStyle(
        fontFamily = AlpineSpaceGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.72).sp,
        fontFeatureSettings = "tnum",
    )
    AlpineCountUpSize.Row -> TextStyle(
        fontFamily = AlpineSpaceGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.16).sp,
        fontFeatureSettings = "tnum",
    )
}

internal fun alpineCountUpDisplay(end: String, progress: Float): String {
    val match = NUMBER.find(end) ?: return end
    val raw = match.value
    val lastComma = raw.lastIndexOf(',')
    val lastDot = raw.lastIndexOf('.')
    val decimalComma = lastComma >= 0 && lastComma > lastDot && raw.substring(lastComma + 1).length != 3
    val decimalDot = lastDot >= 0 && lastDot > lastComma && raw.substring(lastDot + 1).length != 3
    val groupSep = when {
        decimalComma -> "."
        decimalDot -> ","
        lastDot >= 0 -> "."
        lastComma >= 0 -> ","
        else -> ""
    }
    val normalized = raw.replace(".", "").replace(",", "").let { digits ->
        val fractionDigits = when {
            decimalComma -> raw.substring(lastComma + 1)
            decimalDot -> raw.substring(lastDot + 1)
            else -> ""
        }
        if (fractionDigits.isEmpty()) digits else digits.dropLast(fractionDigits.length) + "." + fractionDigits
    }
    val number = normalized.toDoubleOrNull() ?: return end
    val fraction = when {
        decimalComma -> raw.substring(lastComma + 1).length
        decimalDot -> raw.substring(lastDot + 1).length
        else -> 0
    }
    val scaled = number * progress.coerceIn(0f, 1f)
    val formatted = if (fraction == 0) {
        groupInteger(abs(scaled).roundToInt().toString(), groupSep)
    } else {
        val pattern = "%.${fraction}f".format(java.util.Locale.US, abs(scaled))
        val whole = pattern.substringBefore('.')
        val frac = pattern.substringAfter('.')
        val grouped = groupInteger(whole, groupSep)
        val decimalSep = if (decimalComma) "," else "."
        "$grouped$decimalSep$frac"
    }
    val signed = if (scaled < 0) "-$formatted" else formatted
    return end.replaceRange(match.range, signed)
}

private fun groupInteger(digits: String, separator: String): String {
    if (separator.isEmpty()) return digits
    return digits.reversed().chunked(3).joinToString(separator).reversed()
}

private val NUMBER = Regex("""-?\d{1,3}(?:[.,]\d{3})*(?:[.,]\d+)?|-?\d+(?:[.,]\d+)?""")
