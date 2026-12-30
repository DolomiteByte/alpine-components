package com.dolomitebyte.alpine.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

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

/** Formats [value] times the count-up progress with [format], and exposes the end value to accessibility. */
@Composable
fun AlpineCountUpNumber(
    value: Double,
    format: (Double) -> String,
    modifier: Modifier = Modifier,
    countUp: Boolean = true,
    style: TextStyle,
    color: Color = Color.Unspecified,
) {
    val progress = rememberAlpineCountUpProgress(value, countUp)
    val shown = if (progress >= 1f) value else value * progress
    val end = format(value)
    AlpineText(
        text = format(shown),
        modifier = modifier.semantics { contentDescription = end },
        style = style.withTabularNumbers(),
        color = color,
    )
}

/**
 * Counts a formatted metric string up on first appearance. Non-numeric strings stay unchanged.
 * The visible text keeps the end value's prefix, suffix, and separators.
 */
@Composable
fun AlpineCountUpText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    countUp: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
) {
    val progress = rememberAlpineCountUpProgress(text, countUp)
    val shown = if (progress >= 1f) text else alpineCountUpDisplay(text, progress)
    AlpineText(
        text = shown,
        modifier = modifier.semantics { contentDescription = text },
        style = style.withTabularNumbers(),
        color = color,
        maxLines = maxLines,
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
        val grouped = abs(scaled).roundToInt().toString()
        if (groupSep.isEmpty()) grouped else grouped.reversed().chunked(3).joinToString(groupSep).reversed()
    } else {
        val pattern = "%.${fraction}f".format(java.util.Locale.US, abs(scaled))
        if (decimalComma) pattern.replace('.', ',') else pattern
    }
    val signed = if (scaled < 0) "-$formatted" else formatted
    return end.replaceRange(match.range, signed)
}

private val NUMBER = Regex("""-?\d{1,3}(?:[.,]\d{3})*(?:[.,]\d+)?|-?\d+(?:[.,]\d+)?""")
