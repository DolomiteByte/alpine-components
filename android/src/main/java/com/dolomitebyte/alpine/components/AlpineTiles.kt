package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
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
    darkTheme: Boolean = alpineDarkTheme(),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val border = when (variant) {
        AlpineTileVariant.Accent -> colors.accent.primary.copy(alpha = 0.70f)
        AlpineTileVariant.DashedEmpty -> colors.borderStrong
        else -> colors.hairline
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .then(
                if (variant == AlpineTileVariant.DashedEmpty) {
                    Modifier.dashedBorder(border, 0.dp)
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
}

@Composable
fun AlpineEmptyChart(
    message: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    title: String? = null,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .padding(start = 20.dp, end = 20.dp, top = 18.dp)
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .dashedBorder(colors.borderStrong, 14.dp)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (!title.isNullOrBlank()) {
            AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
        }
        AlpineText(message, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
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
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 1.dp.toPx()), 0f),
        )
        if (radius <= 0.dp) {
            drawRect(color = color, style = stroke)
        } else {
            drawRoundRect(
                color = color,
                cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
                style = stroke,
            )
        }
    }

@Composable
fun AlpineSectionGroupTile(
    title: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.fillMaxWidth().alpineFlatTile(colors).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineText(title, AlpineTypography.Default.sectionHeader, color = colors.textPrimary)
        content()
    }
}

@Composable
fun AlpineMonogram(
    text: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface2, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(
            text.take(2),
            AlpineTypography.Default.monogram,
            color = colors.textSecondary,
        )
    }
}

data class AlpineTileGridItem(
    val label: String,
    val value: String,
    val hint: String,
    val onClick: (() -> Unit)? = null,
    val id: String = label,
)

/** DB Metrics 2-column tile grid: 92 dp cells, hairline separators, 20/14 padding. */
@Composable
fun AlpineTileGrid(
    tiles: List<AlpineTileGridItem>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    @Suppress("UNUSED_PARAMETER") topBorder: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()
                drawAlpineHairlineTop(colors.hairline)
            },
    ) {
        tiles.chunked(2).forEachIndexed { rowIndex, pair ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                pair.forEachIndexed { index, tile ->
                    Column(
                        Modifier
                            .weight(1f)
                            .alpineEnter(rowIndex * 2 + index)
                            .heightIn(min = 92.dp)
                            .fillMaxHeight()
                            .then(tile.onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
                            .drawWithContent {
                                drawContent()
                                drawAlpineHairlineBottom(colors.hairline)
                                if (index == 0 && pair.size > 1) {
                                    drawAlpineHairlineEnd(colors.hairline)
                                }
                            }
                            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
                    ) {
                        AlpineText(
                            tile.label,
                            androidx.compose.ui.text.TextStyle(
                                fontFamily = AlpineManrope,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                        AlpineCountUp(
                            value = tile.value,
                            modifier = Modifier.padding(top = 6.dp),
                            size = AlpineCountUpSize.Kpi,
                            darkTheme = darkTheme,
                            countUp = false,
                            style = AlpineTypography.Default.tileNumber,
                        )
                        AlpineText(
                            tile.hint,
                            AlpineTypography.Default.deltaSmall.copy(fontFeatureSettings = null),
                            Modifier.padding(top = 4.dp),
                            colors.textSecondary,
                        )
                    }
                }
                if (pair.size == 1) {
                    Box(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }
}

/** DB Metrics stat strip with hairlines and 20/13 padding. */
@Composable
fun AlpineStatStrip(
    items: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .drawWithContent {
                drawContent()
                drawAlpineHairlineTop(colors.hairline)
                drawAlpineHairlineBottom(colors.hairline)
            },
    ) {
        items.forEachIndexed { index, (label, value) ->
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (index > 0) {
                            Modifier.drawWithContent {
                                drawContent()
                                drawAlpineHairlineStart(colors.hairline)
                            }
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 20.dp, vertical = 13.dp),
            ) {
                AlpineText(
                    label,
                    androidx.compose.ui.text.TextStyle(
                        fontFamily = AlpineManrope,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                )
                AlpineCountUp(
                    value = value,
                    modifier = Modifier.padding(top = 2.dp),
                    size = AlpineCountUpSize.Row,
                    darkTheme = darkTheme,
                    countUp = false,
                    style = AlpineTypography.Default.stripValue,
                )
            }
        }
    }
}

internal fun DrawScope.drawAlpineHairlineTop(color: Color) {
    val stroke = 1.dp.toPx().coerceAtLeast(1f)
    drawRect(color, Offset.Zero, Size(size.width, stroke))
}

internal fun DrawScope.drawAlpineHairlineBottom(color: Color) {
    val stroke = 1.dp.toPx().coerceAtLeast(1f)
    drawRect(color, Offset(0f, size.height - stroke), Size(size.width, stroke))
}

internal fun DrawScope.drawAlpineHairlineStart(color: Color) {
    val stroke = 1.dp.toPx().coerceAtLeast(1f)
    drawRect(color, Offset.Zero, Size(stroke, size.height))
}

internal fun DrawScope.drawAlpineHairlineEnd(color: Color) {
    val stroke = 1.dp.toPx().coerceAtLeast(1f)
    drawRect(color, Offset(size.width - stroke, 0f), Size(stroke, size.height))
}
