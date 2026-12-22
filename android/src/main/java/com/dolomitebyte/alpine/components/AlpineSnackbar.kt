package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineColorScheme
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion
import kotlinx.coroutines.delay

/** The visual tone of an [AlpineSnackbar]. */
enum class AlpineSnackbarVariant { Default, Info, Warning, Success, Error, Undo }

private val SnackbarShape = RoundedCornerShape(12.dp)

private data class SnackbarColors(
    val surface: Color,
    val text: Color,
    val icon: Color,
    val border: Color,
    val action: Color,
)

private fun snackbarColors(variant: AlpineSnackbarVariant, colors: AlpineColorScheme): SnackbarColors {
    val inverseSurface = if (colors.dark) Color(0xFFF3F4F6) else Color(0xFF0B0C0E)
    val inverseText = if (colors.dark) Color(0xFF0B0C0E) else Color(0xFFF3F4F6)
    val inverseAction = if (colors.dark) {
        colors.accent.accentText
    } else {
        com.dolomitebyte.alpine.components.theme.AlpineAccentPalette.tokens(colors.accentSlot, dark = true).accentText
    }
    return when (variant) {
    AlpineSnackbarVariant.Default, AlpineSnackbarVariant.Undo -> SnackbarColors(
        surface = inverseSurface,
        text = inverseText,
        icon = inverseAction,
        border = Color.Transparent,
        action = inverseAction,
    )
    AlpineSnackbarVariant.Info -> SnackbarColors(
        surface = inverseSurface,
        text = inverseText,
        icon = inverseAction,
        border = Color.Transparent,
        action = inverseAction,
    )
    AlpineSnackbarVariant.Warning -> SnackbarColors(
        surface = colors.warning.bg,
        text = colors.textPrimary,
        icon = colors.warning.fg,
        border = colors.warning.border,
        action = colors.warning.fg,
    )
    AlpineSnackbarVariant.Success -> SnackbarColors(
        surface = colors.success.bg,
        text = colors.textPrimary,
        icon = colors.success.fg,
        border = colors.success.border,
        action = colors.success.fg,
    )
    AlpineSnackbarVariant.Error -> SnackbarColors(
        surface = colors.error.bg,
        text = colors.textPrimary,
        icon = colors.error.fg,
        border = colors.error.border,
        action = colors.error.fg,
    )
    }
}

/**
 * A quiet snackbar on an elevated surface with a hairline border.
 * Info, warning, success, error, and undo variants are supported.
 */
@Composable
fun AlpineSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    variant: AlpineSnackbarVariant = AlpineSnackbarVariant.Default,
    icon: (@Composable (Color) -> Unit)? = null,
    showIcon: Boolean = icon != null || variant != AlpineSnackbarVariant.Default,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    if (message.isBlank()) return
    require((actionText == null && onAction == null) || (!actionText.isNullOrBlank() && onAction != null)) {
        "Provide both actionText and onAction, or neither"
    }
    require(
        (secondaryActionText == null && onSecondaryAction == null) ||
            (!secondaryActionText.isNullOrBlank() && onSecondaryAction != null),
    ) { "Provide both secondaryActionText and onSecondaryAction, or neither" }

    val scheme = alpineColors(darkTheme)
    val colors = snackbarColors(variant, scheme)
    val hasActions = actionText != null || secondaryActionText != null

    BoxWithConstraints(
        modifier = modifier
            .widthIn(max = 560.dp)
            .alpineL3Surface(
                scheme,
                SnackbarShape,
                fill = colors.surface,
                border = if (colors.border == Color.Transparent) Color.Transparent else colors.border,
            )
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        val stacked = maxWidth < 340.dp && hasActions
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SnackbarMessage(message, colors, icon, showIcon, variant)
                SnackbarActions(actionText, onAction, secondaryActionText, onSecondaryAction, colors)
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.weight(1f, fill = false)) {
                    SnackbarMessage(message, colors, icon, showIcon, variant)
                }
                if (hasActions) {
                    SnackbarActions(actionText, onAction, secondaryActionText, onSecondaryAction, colors)
                }
            }
        }
    }
}

@Composable
private fun SnackbarMessage(
    message: String,
    colors: SnackbarColors,
    icon: (@Composable (Color) -> Unit)?,
    showIcon: Boolean,
    variant: AlpineSnackbarVariant,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showIcon) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                when {
                    icon != null -> icon(colors.icon)
                    variant == AlpineSnackbarVariant.Warning || variant == AlpineSnackbarVariant.Error ->
                        AlpineWarningIcon(colors.icon)
                    else -> AlpineCheckIcon(colors.icon)
                }
            }
        }
        AlpineText(
            text = message,
            style = AlpineTypography.Default.bodyMedium,
            color = colors.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SnackbarActions(
    actionText: String?,
    onAction: (() -> Unit)?,
    secondaryActionText: String?,
    onSecondaryAction: (() -> Unit)?,
    colors: SnackbarColors,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (secondaryActionText != null && onSecondaryAction != null) {
            SnackbarAction(secondaryActionText, onSecondaryAction, colors.action)
        }
        if (actionText != null && onAction != null) {
            SnackbarAction(actionText, onAction, colors.action)
        }
    }
}

@Composable
private fun SnackbarAction(text: String, onClick: () -> Unit, color: Color) {
    val interactions = remember { MutableInteractionSource() }
    AlpineText(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = color),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        style = AlpineTypography.Default.labelLarge,
        color = color,
        maxLines = 1,
    )
}

/** Places a transient snackbar above screen content. */
@Composable
fun AlpineSnackbarOverlay(
    visible: Boolean,
    message: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AlpineSnackbarVariant = AlpineSnackbarVariant.Default,
    icon: (@Composable (Color) -> Unit)? = null,
    showIcon: Boolean = icon != null || variant != AlpineSnackbarVariant.Default,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    alignment: Alignment = Alignment.BottomCenter,
    edgePadding: PaddingValues = PaddingValues(16.dp),
    offset: DpOffset = DpOffset.Zero,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
    durationMillis: Long? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    val reduced = rememberAlpineReducedMotion()
    val hold = durationMillis ?: if (actionText.isNullOrBlank()) {
        AlpineMotion.ToastHoldMs.toLong()
    } else {
        AlpineMotion.ToastActionHoldMs.toLong()
    }
    val motionMs = if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.ToastMs
    LaunchedEffect(visible, message, hold) {
        if (visible) {
            delay(hold)
            dismiss()
        }
    }
    Box(modifier.fillMaxSize()) {
        content()
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier
                .align(alignment)
                .windowInsetsPadding(windowInsets)
                .padding(edgePadding)
                .offset(offset.x, offset.y)
                .pointerInput(visible) {
                    var dragged = 0f
                    detectVerticalDragGestures(
                        onDragStart = { dragged = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragged += dragAmount
                            if (dragged > 24.dp.toPx()) dismiss()
                        },
                    )
                },
            enter = fadeIn(tween(motionMs)) + slideInVertically(tween(motionMs)) { it },
            exit = fadeOut(tween(motionMs)) + slideOutVertically(tween(motionMs)) { it },
        ) {
            AlpineSnackbar(
                message = message,
                variant = variant,
                icon = icon,
                showIcon = showIcon,
                actionText = actionText,
                onAction = onAction,
                secondaryActionText = secondaryActionText,
                onSecondaryAction = onSecondaryAction,
                darkTheme = darkTheme,
            )
        }
    }
}

@Preview(name = "Snackbar light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Snackbar dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineSnackbarPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AlpineSnackbar("Änderungen gespeichert", darkTheme = dark)
            AlpineSnackbar("Neue Funktionen sind verfügbar.", variant = AlpineSnackbarVariant.Info, actionText = "Ansehen", onAction = {}, darkTheme = dark)
            AlpineSnackbar("Die Verbindung ist unterbrochen.", variant = AlpineSnackbarVariant.Warning, darkTheme = dark)
        }
    }
}
