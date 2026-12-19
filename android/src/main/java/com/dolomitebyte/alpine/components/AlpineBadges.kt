package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
) {
    val colors = alpineColors(darkTheme)
    val (fg, bg, border) = badgeColors(tone, colors)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) icon(fg)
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
) {
    val colors = alpineColors(darkTheme)
    val fill = when (tone) {
        AlpineStatusDotTone.Taken -> colors.success.fg
        AlpineStatusDotTone.Skipped -> colors.textMuted
        AlpineStatusDotTone.Pending -> colors.warning.fg
        AlpineStatusDotTone.Missed -> colors.error.fg
    }
    Box(modifier.size(8.dp).clip(CircleShape).background(fill))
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
    val radius = when (size) {
        AlpineIconWellSize.Small -> 8.dp
        AlpineIconWellSize.Medium -> 10.dp
        AlpineIconWellSize.Large -> 14.dp
    }
    val (bg, fg) = when (tone) {
        AlpineIconWellTone.Neutral -> colors.surfaceElevated to colors.textSecondary
        AlpineIconWellTone.Accent -> colors.accent.primaryContainer to colors.accent.onPrimaryContainer
        AlpineIconWellTone.Success -> colors.success.bg to colors.success.fg
        AlpineIconWellTone.Warning -> colors.warning.bg to colors.warning.fg
        AlpineIconWellTone.Error -> colors.error.bg to colors.error.fg
    }
    Box(
        modifier = modifier
            .size(dim)
            .clip(RoundedCornerShape(radius))
            .background(bg)
            .border(1.dp, colors.hairline, RoundedCornerShape(radius)),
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
) {
    val colors = alpineColors(darkTheme)
    val status = bannerStatus(tone, colors)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(status.bg)
            .border(1.dp, status.border, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            AlpineIconWell(size = AlpineIconWellSize.Small, tone = bannerWell(tone), darkTheme = darkTheme) {
                AlpineWarningIcon(it)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
                Spacer(Modifier.height(4.dp))
                AlpineText(message, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
            }
            if (onDismiss != null) {
                AlpineIconButton(onClick = onDismiss, contentDescription = "Dismiss", darkTheme = darkTheme) {
                    AlpineCloseIcon(it)
                }
            }
        }
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(Modifier.height(12.dp))
            AlpineSecondaryButton(actionLabel, onAction, darkTheme = darkTheme)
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
        AlpineBannerTone.Info, AlpineBannerTone.Privacy -> AlpineStatusColors(colors.accent.accentText, colors.surface, colors.hairline)
        AlpineBannerTone.Warning, AlpineBannerTone.Permission -> colors.warning
        AlpineBannerTone.Error -> colors.error
        AlpineBannerTone.Success -> colors.success
    }

private fun bannerWell(tone: AlpineBannerTone): AlpineIconWellTone = when (tone) {
    AlpineBannerTone.Info, AlpineBannerTone.Privacy -> AlpineIconWellTone.Accent
    AlpineBannerTone.Warning, AlpineBannerTone.Permission -> AlpineIconWellTone.Warning
    AlpineBannerTone.Error -> AlpineIconWellTone.Error
    AlpineBannerTone.Success -> AlpineIconWellTone.Success
}
