package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineDisabledAlpha
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import kotlinx.coroutines.delay

enum class AlpineButtonType { Primary, Secondary, Ghost, Destructive, Icon, Tonal, IconGhost }

enum class AlpineButtonSize { Sm, Md, Lg }

enum class AlpineButtonRadius { Compact, Default, Pill, Circle }

enum class AlpineButtonWidth { Fit, Full }

/**
 * Unified Alpine v2-alpha button. Existing [AlpinePrimaryButton] and sibling
 * helpers remain available and route through this implementation.
 */
@Composable
fun AlpineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: AlpineButtonType = AlpineButtonType.Primary,
    size: AlpineButtonSize = AlpineButtonSize.Md,
    radius: AlpineButtonRadius = AlpineButtonRadius.Default,
    width: AlpineButtonWidth = AlpineButtonWidth.Fit,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    loading: Boolean = false,
    success: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    icon: (@Composable (Color) -> Unit)? = null,
    contentDescription: String? = null,
    loadingOnly: Boolean = false,
    successText: String? = null,
    secondary: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val interactive = enabled && !loading && !success
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val hovered by interactions.collectIsHoveredAsState()
    val focused by interactions.collectIsFocusedAsState()
    val loadingDescription = stringResource(R.string.alpine_button_loading)
    val radiusDp = when (radius) {
        AlpineButtonRadius.Compact -> 8.dp
        AlpineButtonRadius.Default -> 12.dp
        AlpineButtonRadius.Pill, AlpineButtonRadius.Circle -> 999.dp
    }
    val animatedRadius by androidx.compose.animation.core.animateDpAsState(
        targetValue = radiusDp,
        animationSpec = tween(
            if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.ButtonRadiusMs,
            easing = AlpineMotion.DecelerateEasing,
        ),
        label = "button radius",
    )
    val shape = RoundedCornerShape(animatedRadius)
    val visualHeight = when (size) {
        AlpineButtonSize.Sm -> 36.dp
        AlpineButtonSize.Md -> 44.dp
        AlpineButtonSize.Lg -> 56.dp
    }
    val padH = when (size) {
        AlpineButtonSize.Sm -> 12.dp
        AlpineButtonSize.Md -> 18.dp
        AlpineButtonSize.Lg -> 24.dp
    }
    val scale by animateFloatAsState(
        targetValue = if (pressed && interactive && !reduced) AlpineMotion.PressScale else 1f,
        animationSpec = if (pressed) {
            tween(AlpineMotion.ButtonPressMs, easing = AlpineMotion.StandardEasing)
        } else {
            spring(stiffness = 600f, dampingRatio = 0.82f)
        },
        label = "button press scale",
    )
    val fill = buttonFill(type, enabled, pressed, hovered, success, colors, secondary)
    val content = buttonContent(type, enabled, success, colors, secondary)
    val border = buttonBorder(type, enabled, colors, secondary)
    var lockedWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val iconOnly = type == AlpineButtonType.Icon ||
        type == AlpineButtonType.IconGhost ||
        radius == AlpineButtonRadius.Circle ||
        (text.isBlank() && icon != null)
    val successScale by animateFloatAsState(
        targetValue = if (success) 1f else 0.6f,
        animationSpec = tween(if (reduced) AlpineMotion.ReducedMotionMs else 200, easing = AlpineMotion.DecelerateEasing),
        label = "success check",
    )

    Box(
        modifier = modifier
            .then(if (width == AlpineButtonWidth.Full) Modifier.fillMaxWidth() else Modifier)
            .then(
                if (lockedWidth > 0 && (loading || success)) {
                    Modifier.widthIn(min = with(density) { lockedWidth.toDp() })
                } else {
                    Modifier
                },
            )
            .defaultMinSize(
                minWidth = if (iconOnly || radius == AlpineButtonRadius.Circle) 48.dp else 88.dp,
                minHeight = 48.dp,
            )
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .alpha(if (enabled) 1f else AlpineDisabledAlpha)
            .alpineFocusRing(focused, colors.accent.focus, animatedRadius, interactive)
            .hoverable(interactionSource = interactions, enabled = interactive)
            .semantics(mergeDescendants = true) {
                if (loading) stateDescription = loadingDescription
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = content),
                enabled = interactive,
                role = Role.Button,
                onClick = {
                    if (type == AlpineButtonType.Destructive) haptics.reject() else haptics.tick()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (radius == AlpineButtonRadius.Circle) {
                        Modifier.size(48.dp)
                    } else {
                        Modifier.heightIn(min = visualHeight)
                    },
                )
                .then(if (width == AlpineButtonWidth.Full) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .background(fill)
                .then(if (border != Color.Transparent) Modifier.border(1.dp, border, shape) else Modifier)
                .onSizeChanged { if (!loading && !success) lockedWidth = it.width }
                .padding(horizontal = if (iconOnly) 0.dp else padH),
            contentAlignment = Alignment.Center,
        ) {
        AnimatedContent(
            targetState = when {
                success -> "success"
                loading -> "loading"
                else -> "label"
            },
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(150))
            },
            label = "button content",
        ) { state ->
            when (state) {
                "success" -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AlpineCheckIcon(content, Modifier.size(20.dp).scale(successScale))
                    if (!successText.isNullOrBlank()) {
                        AlpineText(successText, alpineButtonTextStyle(size), color = content)
                    }
                }
                "loading" -> if (iconOnly || loadingOnly) {
                    AlpineButtonLoadingIndicator(content)
                } else {
                    AlpineButtonContent(
                        text = text,
                        color = content,
                        leadingIcon = null,
                        trailingIcon = null,
                        loading = true,
                        textStyle = alpineButtonTextStyle(size),
                    )
                }
                else -> if (iconOnly) {
                    Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                        (icon ?: leadingIcon)?.invoke(content)
                    }
                } else {
                    AlpineButtonContent(
                        text = text,
                        color = content,
                        leadingIcon = leadingIcon,
                        trailingIcon = trailingIcon,
                        loading = false,
                        textStyle = alpineButtonTextStyle(size),
                    )
                }
            }
        }
        }
    }
}

@Composable
fun AlpineSplitCtaRow(
    secondaryText: String,
    onSecondary: () -> Unit,
    primaryText: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineSecondaryButton(secondaryText, onSecondary, Modifier.weight(0.38f), darkTheme = darkTheme)
        AlpinePrimaryButton(primaryText, onPrimary, Modifier.weight(0.62f), darkTheme = darkTheme, showDefaultArrow = false)
    }
}

@Composable
fun AlpineButtonSuccessHost(
    success: Boolean,
    onReset: () -> Unit,
) {
    val reset by androidx.compose.runtime.rememberUpdatedState(onReset)
    LaunchedEffect(success) {
        if (success) {
            delay(AlpineMotion.ButtonSuccessHoldMs.toLong())
            reset()
        }
    }
}

private fun buttonFill(
    type: AlpineButtonType,
    enabled: Boolean,
    pressed: Boolean,
    hovered: Boolean,
    success: Boolean,
    colors: com.dolomitebyte.alpine.components.theme.AlpineColorScheme,
    secondary: Boolean = false,
): Color = when {
    success -> colors.positive
    !enabled -> colors.surfaceSubtle
    type == AlpineButtonType.Primary && pressed -> colors.accent.primary.copy(alpha = 0.88f)
    type == AlpineButtonType.Primary && hovered -> colors.accent.primaryHover
    type == AlpineButtonType.Primary -> colors.accent.primary
    type == AlpineButtonType.Tonal && hovered -> colors.accent.primaryContainer.copy(alpha = 0.88f)
    type == AlpineButtonType.Tonal -> colors.accent.primaryContainer
    type == AlpineButtonType.Secondary && (pressed || hovered) -> colors.surfaceElevated
    type == AlpineButtonType.Secondary || type == AlpineButtonType.Icon -> colors.surfaceRaised
    type == AlpineButtonType.Destructive && secondary && (pressed || hovered) -> Color(0xFFD92D40).copy(alpha = 0.12f)
    type == AlpineButtonType.Destructive && secondary -> Color.Transparent
    type == AlpineButtonType.Destructive && pressed -> Color(0xFFB91C2E)
    type == AlpineButtonType.Destructive -> Color(0xFFD92D40)
    type == AlpineButtonType.Ghost && (pressed || hovered) -> colors.surfaceElevated
    type == AlpineButtonType.IconGhost && (pressed || hovered) -> colors.surfaceElevated
    else -> Color.Transparent
}

private fun buttonContent(
    type: AlpineButtonType,
    enabled: Boolean,
    success: Boolean,
    colors: com.dolomitebyte.alpine.components.theme.AlpineColorScheme,
    secondary: Boolean = false,
): Color = when {
    success -> Color.White
    !enabled -> colors.textDisabled
    type == AlpineButtonType.Primary -> colors.accent.onPrimary
    type == AlpineButtonType.Tonal -> colors.accent.onPrimaryContainer
    type == AlpineButtonType.Ghost || type == AlpineButtonType.IconGhost -> colors.accent.accentText
    type == AlpineButtonType.Destructive && secondary -> Color(0xFFD92D40)
    type == AlpineButtonType.Destructive -> Color.White
    else -> colors.textPrimary
}

private fun buttonBorder(
    type: AlpineButtonType,
    enabled: Boolean,
    colors: com.dolomitebyte.alpine.components.theme.AlpineColorScheme,
    secondary: Boolean = false,
): Color = when {
    !enabled && type != AlpineButtonType.Ghost && type != AlpineButtonType.IconGhost -> colors.hairline
    type == AlpineButtonType.Secondary || type == AlpineButtonType.Icon -> colors.borderStrong
    type == AlpineButtonType.Destructive && secondary -> Color(0xFFD92D40)
    else -> Color.Transparent
}

internal fun AlpineButtonRadius.toDp(): Dp = when (this) {
    AlpineButtonRadius.Compact -> 8.dp
    AlpineButtonRadius.Default -> 12.dp
    AlpineButtonRadius.Pill, AlpineButtonRadius.Circle -> 999.dp
}
