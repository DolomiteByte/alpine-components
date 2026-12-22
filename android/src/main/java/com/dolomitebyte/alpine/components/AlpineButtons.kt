package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.alpineColors

private val ButtonShape = RoundedCornerShape(12.dp)

/** Transparent text action. */
@Composable
fun AlpineGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    loading: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    radius: AlpineButtonRadius = AlpineButtonRadius.Default,
    width: AlpineButtonWidth = AlpineButtonWidth.Fit,
) {
    AlpineButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        type = AlpineButtonType.Ghost,
        radius = radius,
        width = width,
        enabled = enabled,
        darkTheme = darkTheme,
        loading = loading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    )
}

/** Destructive filled action using the error status color. */
@Composable
fun AlpineDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    loading: Boolean = false,
    secondary: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    radius: AlpineButtonRadius = AlpineButtonRadius.Default,
    width: AlpineButtonWidth = AlpineButtonWidth.Fit,
) {
    AlpineButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        type = AlpineButtonType.Destructive,
        radius = radius,
        width = width,
        enabled = enabled,
        darkTheme = darkTheme,
        loading = loading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    )
}

/** 48 dp icon button with an optional hairline surface. */
@Composable
fun AlpineIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    outlined: Boolean = false,
    icon: @Composable (Color) -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val fill = when {
        pressed && enabled -> colors.surfaceElevated
        outlined -> colors.surface
        else -> Color.Transparent
    }
    val tint = if (enabled) colors.textPrimary else colors.textDisabled
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .size(48.dp)
            .alpineFocusRing(focused, colors.accent.focus, 8.dp, enabled)
            .clip(shape)
            .background(fill)
            .then(if (outlined) Modifier.border(1.dp, colors.hairline, shape) else Modifier)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.textPrimary),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { icon(tint) }
    }
}
