package com.dolomitebyte.alpine.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineStatusColors
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

enum class AlpineBadgeTone { Neutral, Success, Warning, Error, Accent }

enum class AlpineStatusDotTone { Taken, Skipped, Pending, Missed }

enum class AlpineBannerTone { Info, Warning, Error, Success, Permission, Privacy }

enum class AlpineIconWellSize { Small, Medium, Large }

enum class AlpineIconWellTone { Neutral, Accent, Success, Warning, Error }

@Composable
fun AlpineStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: AlpineBadgeTone = AlpineBadgeTone.Neutral,
    darkTheme: Boolean = isSystemInDarkTheme(),
    icon: (@Composable (Color) -> Unit)? = null,
    live: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val (fg, bg, border) = badgeColors(tone, colors)
    val pill = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(pill)
            .background(bg)
            .border(1.dp, border, pill)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .height(32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (live) {
            AlpineLivePulse(colors.positive)
        } else if (icon != null) {
            icon(fg)
        } else if (tone != AlpineBadgeTone.Neutral) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(fg))
        }
        AlpineText(
            text,
            AlpineTypography.Default.caption.withTabularNumbers(),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AlpineBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: AlpineBadgeTone = AlpineBadgeTone.Neutral,
    darkTheme: Boolean = isSystemInDarkTheme(),
    count: Int? = null,
) {
    if (count != null) {
        AlpineCountBadge(count = count, modifier = modifier, darkTheme = darkTheme)
    } else {
        AlpineStatusBadge(text = text, modifier = modifier, tone = tone, darkTheme = darkTheme)
    }
}

@Composable
fun AlpineCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    visible: Boolean = count > 0,
) {
    val colors = alpineColors(darkTheme)
    val label = when {
        count >= 100 -> "99+"
        else -> count.coerceAtLeast(0).toString()
    }
    val pop by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(stiffness = 550f, dampingRatio = 0.72f),
        label = "badge pop",
    )
    AnimatedVisibility(
        visible = visible,
        exit = scaleOut(tween(AlpineMotion.QuickMs)) + fadeOut(tween(AlpineMotion.QuickMs)),
    ) {
        Box(
            modifier = modifier
                .scale(0.7f + 0.3f * pop)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.error.fg)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            AlpineText(label, AlpineTypography.Default.caption.withTabularNumbers(), color = Color.White)
        }
    }
}

@Composable
fun AlpineTrendBadge(
    text: String,
    modifier: Modifier = Modifier,
    positive: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
) = AlpineStatusBadge(
    text = text,
    modifier = modifier,
    tone = if (positive) AlpineBadgeTone.Success else AlpineBadgeTone.Warning,
    darkTheme = darkTheme,
)

@Composable
fun AlpineStatusDot(
    modifier: Modifier = Modifier,
    tone: AlpineStatusDotTone = AlpineStatusDotTone.Pending,
    darkTheme: Boolean = isSystemInDarkTheme(),
    live: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val fill = when (tone) {
        AlpineStatusDotTone.Taken -> colors.success.fg
        AlpineStatusDotTone.Skipped -> colors.textMuted
        AlpineStatusDotTone.Pending -> colors.warning.fg
        AlpineStatusDotTone.Missed -> colors.error.fg
    }
    Box(modifier.size(if (live) 11.dp else 8.dp), contentAlignment = Alignment.Center) {
        if (live) AlpineLivePulse(fill) else Box(Modifier.size(8.dp).clip(CircleShape).background(fill))
    }
}

@Composable
private fun AlpineLivePulse(color: Color) {
    val pulse by rememberInfiniteTransition(label = "live pulse").animateFloat(
        initialValue = 1f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = AlpineMotion.DecelerateEasing), RepeatMode.Restart),
        label = "live pulse scale",
    )
    val alpha by rememberInfiniteTransition(label = "live pulse alpha").animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "live pulse fade",
    )
    Box(contentAlignment = Alignment.Center) {
        Box(Modifier.size(6.dp * pulse).clip(CircleShape).background(color.copy(alpha = alpha)))
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
    }
}

@Composable
fun AlpineIconWell(
    modifier: Modifier = Modifier,
    size: AlpineIconWellSize = AlpineIconWellSize.Medium,
    tone: AlpineIconWellTone = AlpineIconWellTone.Neutral,
    darkTheme: Boolean = isSystemInDarkTheme(),
    icon: @Composable (Color) -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val dim: Dp = when (size) {
        AlpineIconWellSize.Small -> 32.dp
        AlpineIconWellSize.Medium -> 40.dp
        AlpineIconWellSize.Large -> 48.dp
    }
    val radius = 10.dp
    val (bg, fg, border) = when (tone) {
        AlpineIconWellTone.Neutral -> Triple(colors.surfaceElevated, colors.textSecondary, colors.hairline)
        AlpineIconWellTone.Accent -> Triple(
            colors.accent.primary.copy(alpha = if (colors.dark) 0.16f else 0.08f),
            colors.accent.primary,
            colors.accent.primary.copy(alpha = 0.45f),
        )
        AlpineIconWellTone.Success -> Triple(colors.success.bg, colors.success.fg, colors.success.border)
        AlpineIconWellTone.Warning -> Triple(colors.warning.bg, colors.warning.fg, colors.warning.border)
        AlpineIconWellTone.Error -> Triple(colors.error.bg, colors.error.fg, colors.error.border)
    }
    Box(
        modifier = modifier
            .size(dim)
            .clip(RoundedCornerShape(radius))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { icon(fg) }
    }
}

@Composable
fun AlpineBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    tone: AlpineBannerTone = AlpineBannerTone.Info,
    darkTheme: Boolean = isSystemInDarkTheme(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    visible: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    val status = bannerStatus(tone, colors)
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(AlpineMotion.StandardMs)) + androidx.compose.animation.shrinkVertically(),
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .alpineFlatTile(colors, border = status.border, fill = status.bg)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                AlpineText(title, AlpineTypography.Default.titleMedium, color = status.fg)
                Spacer(Modifier.height(2.dp))
                AlpineText(message, AlpineTypography.Default.caption, color = colors.textSecondary)
            }
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                AlpineText(
                    actionLabel,
                    AlpineTypography.Default.labelMedium,
                    Modifier
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    status.fg,
                )
            }
            if (onDismiss != null) {
                AlpineIconButton(onClick = onDismiss, contentDescription = "Dismiss", darkTheme = darkTheme) {
                    AlpineCloseIcon(it)
                }
            }
        }
    }
}

@Composable
fun AlpineInfoBanner(title: String, message: String, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme(), actionLabel: String? = null, onAction: (() -> Unit)? = null) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Info, darkTheme, actionLabel, onAction)

@Composable
fun AlpineWarningBanner(title: String, message: String, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme(), actionLabel: String? = null, onAction: (() -> Unit)? = null) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Warning, darkTheme, actionLabel, onAction)

@Composable
fun AlpineErrorBanner(title: String, message: String, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme(), actionLabel: String? = null, onAction: (() -> Unit)? = null, onDismiss: (() -> Unit)? = null) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Error, darkTheme, actionLabel, onAction, onDismiss)

@Composable
fun AlpineSuccessBanner(title: String, message: String, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme()) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Success, darkTheme)

@Composable
fun AlpinePermissionBanner(title: String, message: String, actionLabel: String, onAction: () -> Unit, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme()) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Permission, darkTheme, actionLabel, onAction)

@Composable
fun AlpinePrivacyBanner(title: String, message: String, modifier: Modifier = Modifier, darkTheme: Boolean = isSystemInDarkTheme()) =
    AlpineBanner(title, message, modifier, AlpineBannerTone.Privacy, darkTheme)

private fun badgeColors(tone: AlpineBadgeTone, colors: com.dolomitebyte.alpine.components.theme.AlpineColorScheme): Triple<Color, Color, Color> =
    when (tone) {
        AlpineBadgeTone.Neutral -> Triple(colors.textSecondary, colors.surfaceElevated, colors.hairline)
        AlpineBadgeTone.Success -> Triple(colors.success.fg, colors.success.bg, colors.success.border)
        AlpineBadgeTone.Warning -> Triple(colors.warning.fg, colors.warning.bg, colors.warning.border)
        AlpineBadgeTone.Error -> Triple(colors.error.fg, colors.error.bg, colors.error.border)
        AlpineBadgeTone.Accent -> Triple(colors.accent.onPrimaryContainer, colors.accent.primaryContainer, colors.accent.focus)
    }

private fun bannerStatus(tone: AlpineBannerTone, colors: com.dolomitebyte.alpine.components.theme.AlpineColorScheme): AlpineStatusColors =
    when (tone) {
        AlpineBannerTone.Info, AlpineBannerTone.Privacy -> AlpineStatusColors(
            colors.accent.accentText,
            colors.accent.primary.copy(alpha = 0.06f),
            colors.accent.primary.copy(alpha = 0.60f),
        )
        AlpineBannerTone.Warning, AlpineBannerTone.Permission -> AlpineStatusColors(
            colors.warning.fg,
            colors.warning.fg.copy(alpha = 0.06f),
            colors.warning.fg.copy(alpha = 0.60f),
        )
        AlpineBannerTone.Error -> AlpineStatusColors(
            colors.error.fg,
            colors.error.fg.copy(alpha = 0.06f),
            colors.error.fg.copy(alpha = 0.60f),
        )
        AlpineBannerTone.Success -> colors.success
    }
