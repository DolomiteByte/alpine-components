package com.dolomitebyte.alpine.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

enum class AlpineTileVariant { Default, Interactive, Accent, DashedEmpty, SectionGroup }

/** Flat Alpine tile. Transparent on canvas, 0 dp corners, 1 dp hairline. */
@Composable
fun AlpineTile(
    modifier: Modifier = Modifier,
    variant: AlpineTileVariant = AlpineTileVariant.Default,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val border = when (variant) {
        AlpineTileVariant.Accent -> colors.accent.primary.copy(alpha = 0.70f)
        AlpineTileVariant.DashedEmpty -> colors.borderStrong
        else -> colors.hairline
    }
    val shapeRadius = if (variant == AlpineTileVariant.DashedEmpty) 14.dp else 0.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .then(
                if (variant == AlpineTileVariant.DashedEmpty) {
                    Modifier.dashedBorder(border, 14.dp)
                } else {
                    Modifier.alpineFlatTile(colors, border = border)
                },
            )
            .then(
                if (onClick != null || variant == AlpineTileVariant.Interactive) {
                    Modifier.clickable(role = Role.Button, onClick = onClick ?: {})
                } else {
                    Modifier
                },
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
    @Suppress("UNUSED_VARIABLE")
    val unused = shapeRadius
}

@Composable
fun AlpineEmptyChart(
    message: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
            .dashedBorder(colors.borderStrong, 14.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(message, AlpineTypography.Default.bodyMedium, color = colors.textMuted)
    }
}

internal fun Modifier.dashedBorder(color: Color, radius: androidx.compose.ui.unit.Dp): Modifier =
    this.then(
        Modifier.background(Color.Transparent),
    ).drawDashed(color, radius)

private fun Modifier.drawDashed(color: Color, radius: androidx.compose.ui.unit.Dp): Modifier =
    drawBehind {
        val stroke = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f),
        )
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
            style = stroke,
        )
    }

@Composable
fun AlpineSectionGroupTile(
    title: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.fillMaxWidth().alpineFlatTile(colors).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineText(title.uppercase(), AlpineTypography.Default.caption, color = colors.textMuted)
        content()
    }
}

@Composable
fun AlpineMonogram(
    text: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Box(
        modifier = modifier
            .background(colors.surfaceElevated, RoundedCornerShape(10.dp))
            .padding(0.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .background(colors.surfaceElevated, RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            AlpineText(
                text.take(2),
                AlpineTypography.Default.caption.withTabularNumbers(),
                color = colors.textPrimary,
            )
        }
    }
}
