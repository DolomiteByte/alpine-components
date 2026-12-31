package com.dolomitebyte.alpine.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineColorScheme
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withAlpineMetrics

@Composable
internal fun AlpineText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val resolved = (if (color == Color.Unspecified) style else style.copy(color = color)).let { current ->
        val withFamily = if (current.fontFamily == null) current.copy(fontFamily = AlpineManrope) else current
        withFamily.withAlpineMetrics()
    }
    BasicText(
        text = text,
        modifier = modifier,
        style = resolved,
        maxLines = maxLines,
        overflow = overflow,
    )
}

internal fun Modifier.alpineFocusRing(
    focused: Boolean,
    color: Color,
    radius: Dp,
    enabled: Boolean = true,
): Modifier = drawWithContent {
    drawContent()
    if (focused && enabled) {
        val stroke = 2.dp.toPx()
        val gap = 2.dp.toPx()
        val inset = gap + stroke / 2f
        drawRoundRect(
            color = color,
            topLeft = Offset(-inset, -inset),
            size = Size(size.width + inset * 2f, size.height + inset * 2f),
            cornerRadius = CornerRadius(radius.toPx() + gap),
            style = Stroke(stroke),
        )
    }
}

internal fun Modifier.alpineHairlineSurface(
    colors: AlpineColorScheme,
    shape: RoundedCornerShape,
    fill: Color = colors.surface,
    border: Color = colors.hairline,
): Modifier = clip(shape).background(fill).border(1.dp, border, shape)

/** Flat 0 dp tile: transparent fill, 1 dp hairline on every edge, no elevation. */
internal fun Modifier.alpineFlatTile(
    colors: AlpineColorScheme,
    border: Color = colors.hairline,
    fill: Color = Color.Transparent,
): Modifier = background(fill).drawWithContent {
    drawContent()
    val stroke = 1.dp.toPx().coerceAtLeast(1f)
    drawRect(border, Offset.Zero, Size(size.width, stroke))
    drawRect(border, Offset(0f, size.height - stroke), Size(size.width, stroke))
    drawRect(border, Offset.Zero, Size(stroke, size.height))
    drawRect(border, Offset(size.width - stroke, 0f), Size(stroke, size.height))
}

/** L3 overlay surface with modal shadow. Regular tiles must not use this. */
internal fun Modifier.alpineL3Surface(
    colors: AlpineColorScheme,
    shape: RoundedCornerShape,
    fill: Color = colors.sheetSurface,
    border: Color = colors.borderStrong,
): Modifier = this
    .shadow(
        elevation = 16.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = if (colors.dark) 0.55f else 0.22f),
        spotColor = Color.Black.copy(alpha = if (colors.dark) 0.55f else 0.22f),
    )
    .clip(shape)
    .background(fill)
    .border(1.dp, border, shape)

@Composable
internal fun AlpineChevron(
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 1.75.dp,
) {
    Canvas(Modifier.size(iconSize).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.38f, size.height * 0.22f)
            lineTo(size.width * 0.66f, size.height * 0.50f)
            lineTo(size.width * 0.38f, size.height * 0.78f)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
internal fun AlpineBackIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(20.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.22f)
            lineTo(size.width * 0.34f, size.height * 0.50f)
            lineTo(size.width * 0.62f, size.height * 0.78f)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
internal fun AlpineCloseIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(18.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = 1.75.dp.toPx()
        val inset = stroke
        drawLine(tint, Offset(inset, inset), Offset(size.width - inset, size.height - inset), stroke, StrokeCap.Round)
        drawLine(tint, Offset(size.width - inset, inset), Offset(inset, size.height - inset), stroke, StrokeCap.Round)
    }
}

@Composable
internal fun AlpineCheckIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(16.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.52f)
            lineTo(size.width * 0.40f, size.height * 0.74f)
            lineTo(size.width * 0.82f, size.height * 0.28f)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
internal fun AlpinePlusIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(18.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = 1.75.dp.toPx()
        drawLine(tint, Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.78f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(size.width * 0.22f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), stroke, StrokeCap.Round)
    }
}

@Composable
internal fun AlpineMinusIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(18.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = 1.75.dp.toPx()
        drawLine(tint, Offset(size.width * 0.22f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), stroke, StrokeCap.Round)
    }
}

@Composable
internal fun AlpineAppsGridIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(17.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cell = size.minDimension * 0.30f
        val gap = size.minDimension * 0.14f
        val originX = (size.width - (cell * 2f + gap)) / 2f
        val originY = (size.height - (cell * 2f + gap)) / 2f
        val radius = CornerRadius(cell * 0.22f)
        for (row in 0..1) {
            for (col in 0..1) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(originX + col * (cell + gap), originY + row * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = radius,
                    style = stroke,
                )
            }
        }
    }
}

@Composable
internal fun AlpineSearchIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(18.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(tint, radius = size.minDimension * 0.28f, center = Offset(size.width * 0.44f, size.height * 0.44f), style = stroke)
        drawLine(
            tint,
            Offset(size.width * 0.64f, size.height * 0.64f),
            Offset(size.width * 0.82f, size.height * 0.82f),
            1.75.dp.toPx(),
            StrokeCap.Round,
        )
    }
}

@Composable
internal fun AlpineClockIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(26.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round)
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(tint, radius = size.minDimension * 0.38f, center = center, style = stroke)
        drawLine(tint, center, Offset(center.x, center.y - size.height * 0.18f), 1.75.dp.toPx(), StrokeCap.Round)
        drawLine(tint, center, Offset(center.x + size.width * 0.14f, center.y), 1.75.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
internal fun AlpineWarningIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(Modifier.size(16.dp).then(modifier).clearAndSetSemantics {}) {
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.50f, size.height * 0.12f)
            lineTo(size.width * 0.90f, size.height * 0.86f)
            lineTo(size.width * 0.10f, size.height * 0.86f)
            close()
        }
        drawPath(path, tint, style = stroke)
        drawLine(tint, Offset(size.width * 0.50f, size.height * 0.38f), Offset(size.width * 0.50f, size.height * 0.60f), 1.6.dp.toPx(), StrokeCap.Round)
        drawCircle(tint, radius = 1.1.dp.toPx(), center = Offset(size.width * 0.50f, size.height * 0.72f))
    }
}

@Composable
internal fun rememberScheme(darkTheme: Boolean): AlpineColorScheme = alpineColors(darkTheme)

@Composable
internal fun AlpineIconSlot(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.size(20.dp).then(modifier), contentAlignment = Alignment.Center, content = content)
}
