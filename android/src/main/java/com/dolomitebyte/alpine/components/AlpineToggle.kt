package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineDisabledAlpha
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import kotlin.math.cos
import kotlin.math.sin

enum class AlpineToggleSize { Compact, Standard }

/**
 * A controlled settings switch with a label and optional supporting text.
 * The entire row is a 48 dp or taller switch target.
 */
@Composable
fun AlpineToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    supportingText: String? = null,
    size: AlpineToggleSize = AlpineToggleSize.Standard,
    loading: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberAlpineHaptics()
    val stateText = stringResource(if (checked) R.string.alpine_toggle_on else R.string.alpine_toggle_off)
    val accessibleLabel = if (supportingText.isNullOrBlank()) label else "$label. $supportingText"
    val interactive = enabled && !loading

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (enabled) 1f else AlpineDisabledAlpha)
            .alpineFocusRing(focused, colors.accent.focus, 12.dp, interactive)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibleLabel
                stateDescription = stateText
            }
            .toggleable(
                value = checked,
                enabled = interactive,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = {
                    haptics.tick()
                    onCheckedChange(it)
                },
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            AlpineText(label, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
            if (!supportingText.isNullOrBlank()) {
                Spacer(Modifier.size(4.dp))
                AlpineText(supportingText, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
            }
        }
        Spacer(Modifier.width(12.dp))
        AlpineSwitchTrack(checked, enabled, darkTheme, size, pressed && interactive, loading)
    }
}

/** Animated light and dark switch with sun and moon icons. */
@Composable
fun AlpineThemeToggle(
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showModeLabel: Boolean = false,
) {
    val colors = alpineColors(darkMode)
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val description = stringResource(R.string.alpine_theme_dark_mode)
    val modeLabel = stringResource(
        if (darkMode) R.string.alpine_theme_dark_mode else R.string.alpine_theme_light_mode,
    )
    val stateText = stringResource(if (darkMode) R.string.alpine_toggle_on else R.string.alpine_toggle_off)

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (enabled) 1f else AlpineDisabledAlpha)
            .alpineFocusRing(focused, colors.accent.focus, 16.dp, enabled)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                stateDescription = stateText
            }
            .toggleable(
                value = darkMode,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onDarkModeChange,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AlpineThemeTrack(darkMode, enabled)
        if (showModeLabel) {
            AlpineText(modeLabel, AlpineTypography.Default.labelMedium, color = colors.textPrimary)
        }
    }
}

@Composable
private fun AlpineSwitchTrack(
    checked: Boolean,
    enabled: Boolean,
    darkTheme: Boolean,
    size: AlpineToggleSize,
    pressed: Boolean,
    loading: Boolean,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val trackWidth = if (size == AlpineToggleSize.Compact) 44.dp else 52.dp
    val trackHeight = if (size == AlpineToggleSize.Compact) 26.dp else 32.dp
    val restThumb = if (size == AlpineToggleSize.Compact) 20.dp else 24.dp
    val pressedThumb = if (size == AlpineToggleSize.Compact) 24.dp else 28.dp
    val inset = 3.dp
    val currentThumb = if (pressed) pressedThumb else restThumb
    val checkedOffset = trackWidth - currentThumb - inset
    val track by animateColorAsState(
        if (checked) colors.accent.primary else colors.surfaceElevated,
        tween(if (reduced) 0 else 200),
        label = "switch track",
    )
    val thumb by animateColorAsState(
        if (checked) colors.accent.onPrimary else colors.textSecondary,
        tween(if (reduced) 0 else 200),
        label = "switch thumb",
    )
    val offset by animateDpAsState(
        if (checked) checkedOffset else inset,
        if (reduced) tween(0) else spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "switch thumb offset",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) pressedThumb else restThumb,
        animationSpec = if (reduced) tween(0) else spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "switch squish",
    )
    Box(
        modifier = Modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(RoundedCornerShape(999.dp))
            .background(track)
            .border(1.dp, if (checked) colors.accent.primary else colors.borderStrong, RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AlpineButtonLoadingIndicator(thumb, size = 14.dp)
            }
        } else {
            Box(
                Modifier
                    .offset { IntOffset(offset.roundToPx(), 0) }
                    .size(width = thumbWidth, height = restThumb)
                    .clip(CircleShape)
                    .background(thumb),
            )
        }
    }
}

@Composable
private fun AlpineThemeTrack(darkMode: Boolean, enabled: Boolean) {
    val colors = alpineColors(darkMode)
    val reduced = rememberAlpineReducedMotion()
    val offset by animateDpAsState(if (darkMode) 3.dp else 23.dp, tween(if (reduced) 0 else 200), label = "theme thumb")
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (darkMode) colors.accent.primary else colors.surfaceElevated)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(999.dp)),
    ) {
        Box(
            Modifier
                .offset { IntOffset(offset.roundToPx(), 3.dp.roundToPx()) }
                .size(22.dp)
                .clip(CircleShape)
                .background(if (darkMode) colors.accent.onPrimary else colors.surfaceRaised),
            contentAlignment = Alignment.Center,
        ) {
            if (darkMode) MoonIcon(colors.accent.primary) else SunIcon(colors.accent.primary)
        }
    }
}

@Composable
private fun SunIcon(tint: Color) {
    Canvas(Modifier.size(12.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(tint, radius = size.minDimension * 0.22f, center = c)
        repeat(8) { i ->
            val a = Math.toRadians((i * 45).toDouble())
            val inner = size.minDimension * 0.34f
            val outer = size.minDimension * 0.48f
            drawLine(
                tint,
                Offset(c.x + inner * cos(a).toFloat(), c.y + inner * sin(a).toFloat()),
                Offset(c.x + outer * cos(a).toFloat(), c.y + outer * sin(a).toFloat()),
                1.4.dp.toPx(),
                StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun MoonIcon(tint: Color) {
    Canvas(Modifier.size(12.dp)) {
        val path = Path().apply {
            addOval(androidx.compose.ui.geometry.Rect(Offset.Zero, size))
        }
        drawPath(path, tint, style = Stroke(width = 1.4.dp.toPx()))
        drawCircle(tint, radius = size.minDimension * 0.28f, center = Offset(size.width * 0.62f, size.height * 0.38f))
    }
}

@Preview(name = "Toggles light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Toggles dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineTogglePreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AlpineToggle(true, {}, "Benachrichtigungen", supportingText = "Wichtige Updates erhalten", darkTheme = dark)
            AlpineThemeToggle(dark, {}, showModeLabel = true)
        }
    }
}
