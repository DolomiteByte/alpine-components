package com.dolomitebyte.alpine.components

import androidx.compose.ui.graphics.Color
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import kotlin.math.abs

/** True when dialog actions should stack vertically. */
fun alpineDialogActionsStacked(
    fontScale: Float,
    maxWidthDp: Float,
    narrowWidthDp: Float = 340f,
): Boolean = fontScale >= AlpineMotion.DialogFontScaleStack || maxWidthDp < narrowWidthDp

/**
 * True when a search bar should draw a header label above the field.
 * A missing, blank, or placeholder-matching label stays hidden so the
 * leading icon and in-field placeholder are the only search chrome.
 */
fun alpineSearchBarShowsLabel(label: String?, placeholder: String): Boolean {
    val header = label?.trim().orEmpty()
    if (header.isEmpty()) return false
    return header != placeholder.trim()
}

/** Visible field label, or null when the caller omitted a blank value. */
fun alpineVisibleInputLabel(label: String?): String? =
    label?.trim()?.takeIf { it.isNotEmpty() }

/** Filters number field edits to digits, an optional separator, and a leading minus. */
fun isValidAlpineNumberInput(
    value: String,
    allowDecimal: Boolean,
    allowNegative: Boolean,
): Boolean {
    var separatorSeen = false
    return value.withIndex().all { (index, character) ->
        when {
            character.isDigit() -> true
            character == '-' && allowNegative && index == 0 -> true
            (character == '.' || character == ',') && allowDecimal && !separatorSeen -> {
                separatorSeen = true
                true
            }
            else -> false
        }
    }
}

/** Clamps a 0 to 10 scale value. */
fun alpineScaleValue(value: Int, range: IntRange = 0..10): Int = value.coerceIn(range)

/** Progress in 0..1 for a ring or bar. Values above the goal stay at 1. */
fun alpineProgressFraction(value: Float, goal: Float): Float {
    if (goal <= 0f) return 0f
    return (value / goal).coerceIn(0f, 1f)
}

/** Step state for [MultiStepProgress]. */
enum class AlpineStepState { Completed, Active, Upcoming }

fun alpineStepState(index: Int, currentStep: Int): AlpineStepState = when {
    index < currentStep -> AlpineStepState.Completed
    index == currentStep -> AlpineStepState.Active
    else -> AlpineStepState.Upcoming
}

/** True when a color is a red-dominant mood color that must not be used for mood. */
fun alpineMoodColorIsRed(color: Color): Boolean {
    val r = color.red
    val g = color.green
    val b = color.blue
    return r > 0.55f && r > g + 0.18f && r > b + 0.18f
}

/** Simple markdown block kinds used by [MarkdownEditor] preview. */
enum class AlpineMarkdownBlockKind { Heading, Bullet, Paragraph }

data class AlpineMarkdownBlock(
    val kind: AlpineMarkdownBlockKind,
    val text: String,
)

fun parseAlpineMarkdown(source: String): List<AlpineMarkdownBlock> {
    if (source.isBlank()) return emptyList()
    return source.lines().mapNotNull { raw ->
        val line = raw.trimEnd()
        when {
            line.isBlank() -> null
            line.startsWith("# ") -> AlpineMarkdownBlock(AlpineMarkdownBlockKind.Heading, line.removePrefix("# ").trim())
            line.startsWith("- ") -> AlpineMarkdownBlock(AlpineMarkdownBlockKind.Bullet, line.removePrefix("- ").trim())
            line.startsWith("* ") -> AlpineMarkdownBlock(AlpineMarkdownBlockKind.Bullet, line.removePrefix("* ").trim())
            else -> AlpineMarkdownBlock(AlpineMarkdownBlockKind.Paragraph, line.trim())
        }
    }
}

fun alpineMarkdownWrap(value: String, selectionStart: Int, selectionEnd: Int, marker: String): Pair<String, IntRange> {
    val start = selectionStart.coerceIn(0, value.length)
    val end = selectionEnd.coerceIn(start, value.length)
    val selected = value.substring(start, end)
    val wrapped = marker + selected + marker
    val next = value.replaceRange(start, end, wrapped)
    val cursor = start + wrapped.length
    return next to (cursor..cursor)
}

fun alpineSearchMatches(query: String, candidates: List<String>): List<String> {
    val needle = query.trim()
    if (needle.isEmpty()) return candidates
    return candidates.filter { it.contains(needle, ignoreCase = true) }
}

fun alpineMonthDayCount(year: Int, month: Int): Int {
    val leap = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (leap) 29 else 28
        else -> 0
    }
}

fun alpineZoom(current: Float, delta: Float, min: Float = 1f, max: Float = 4f): Float =
    (current + delta).coerceIn(min, max)

internal fun Color.luminanceApprox(): Float = (0.2126f * red) + (0.7152f * green) + (0.0722f * blue)

internal fun nearlyEqual(a: Float, b: Float, epsilon: Float = 0.002f): Boolean = abs(a - b) <= epsilon
