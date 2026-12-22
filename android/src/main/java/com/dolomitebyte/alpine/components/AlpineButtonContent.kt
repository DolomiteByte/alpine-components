package com.dolomitebyte.alpine.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

@Composable
internal fun AlpineButtonContent(
    text: String,
    color: Color,
    leadingIcon: (@Composable (Color) -> Unit)?,
    trailingIcon: (@Composable (Color) -> Unit)?,
    loading: Boolean,
    defaultTrailingIcon: (@Composable () -> Unit)? = null,
    textStyle: TextStyle = AlpineTypography.Default.labelLarge,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!loading && leadingIcon != null) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                leadingIcon(color)
            }
        }
        AlpineText(
            text = text,
            style = textStyle.copy(textAlign = TextAlign.Center),
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        when {
            loading -> AlpineButtonLoadingIndicator(color)
            trailingIcon != null -> Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                trailingIcon(color)
            }
            defaultTrailingIcon != null -> defaultTrailingIcon()
        }
    }
}

@Composable
internal fun AlpineButtonLoadingIndicator(
    color: Color,
    size: Dp = 18.dp,
) {
    val reduced = rememberAlpineReducedMotion()
    val rotation = if (reduced) {
        0f
    } else {
        rememberInfiniteTransition(label = "Alpine loading").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = LinearEasing)),
            label = "Alpine loading rotation",
        ).value
    }
    Canvas(Modifier.size(size)) {
        val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        drawArc(color.copy(alpha = 0.28f), 0f, 360f, false, style = stroke)
        drawArc(color, rotation - 90f, 270f, false, style = stroke)
    }
}

internal fun alpineButtonTextStyle(size: AlpineButtonSize): TextStyle = when (size) {
    AlpineButtonSize.Sm -> TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    AlpineButtonSize.Md -> TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    )
    AlpineButtonSize.Lg -> TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
}
