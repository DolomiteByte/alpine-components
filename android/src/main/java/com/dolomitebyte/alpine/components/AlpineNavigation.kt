package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/** Root top bar. Height is 56 dp plus status bar insets. */
@Composable
fun AlpineTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    scrolled: Boolean = false,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val duration = if (reduced) AlpineMotion.ReducedMotionMs else 250
    val collapse by animateFloatAsState(
        targetValue = if (scrolled) 1f else 0f,
        animationSpec = tween(duration, easing = AlpineMotion.DecelerateEasing),
        label = "top bar collapse",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null) navigationIcon()
            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                AlpineText(
                    title,
                    if (scrolled) AlpineTypography.Default.appBarTitle else AlpineTypography.Default.titleLarge,
                    Modifier.semantics { heading() }.alpha(1f),
                    colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank() && !scrolled) {
                    AlpineText(
                        subtitle,
                        AlpineTypography.Default.appBarSubtitle,
                        color = colors.textMuted,
                        maxLines = 1,
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .alpha(collapse)
                .background(colors.hairline),
        )
    }
}

/** Secondary top bar with a required status bar inset. */
@Composable
fun AlpineSubTopBar(
    title: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    closeInsteadOfBack: Boolean = false,
    showDivider: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    subtitle: String? = null,
    centeredTitle: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val backDescription = stringResource(
        if (closeInsteadOfBack) R.string.alpine_nav_close else R.string.alpine_nav_back,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 4.dp),
        ) {
            AlpineIconButton(
                onClick = onNavigateBack,
                contentDescription = backDescription,
                darkTheme = darkTheme,
                modifier = Modifier.align(Alignment.CenterStart),
            ) { tint ->
                if (closeInsteadOfBack) AlpineCloseIcon(tint) else AlpineBackIcon(tint)
            }
            Column(
                modifier = Modifier
                    .align(if (centeredTitle) Alignment.Center else Alignment.CenterStart)
                    .padding(
                        start = if (centeredTitle) 56.dp else 56.dp,
                        end = 56.dp,
                    )
                    .semantics { heading() },
                horizontalAlignment = if (centeredTitle) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                AlpineText(
                    text = title,
                    style = AlpineTypography.Default.appBarTitle.copy(
                        textAlign = if (centeredTitle) TextAlign.Center else TextAlign.Start,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AnimatedVisibility(
                    visible = !subtitle.isNullOrBlank(),
                    enter = fadeIn(tween(if (reduced) AlpineMotion.ReducedMotionMs else 200, easing = AlpineMotion.DecelerateEasing)),
                    exit = fadeOut(tween(if (reduced) AlpineMotion.ReducedMotionMs else 200, easing = AlpineMotion.DecelerateEasing)),
                ) {
                    AlpineText(
                        text = subtitle.orEmpty(),
                        style = AlpineTypography.Default.appBarSubtitle.copy(textAlign = TextAlign.Center),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        if (showDivider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
    }
}

/**
 * 56 dp secondary bar for screens that already own their back button and title slot.
 * Title sits beside the 48 dp navigation control, matching the TheraBuddy Soll frames.
 */
@Composable
fun AlpineSubTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .semantics { heading() },
            ) {
                title()
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (showDivider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
    }
}

/** DB Metrics section header: optional hairline, 20 dp inset, 13/18 Manrope 700. */
@Composable
fun AlpineSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    right: String? = null,
    border: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    Column(modifier.fillMaxWidth()) {
        if (border) {
            Spacer(Modifier.height(12.dp))
            AlpineDivider(darkTheme = darkTheme)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = if (!actionLabel.isNullOrBlank()) 8.dp else 20.dp,
                    top = 22.dp,
                    bottom = 8.dp,
                )
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlpineText(
                title,
                AlpineTypography.Default.sectionHeader,
                Modifier.weight(1f),
                colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!right.isNullOrBlank()) {
                AlpineText(
                    right,
                    androidx.compose.ui.text.TextStyle(
                        fontFamily = AlpineManrope,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                )
            }
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AlpineText(
                        actionLabel,
                        androidx.compose.ui.text.TextStyle(
                            fontFamily = AlpineManrope,
                            fontWeight = FontWeight(650),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = colors.accent.accentText,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** 1 dp hairline divider. */
@Composable
fun AlpineDivider(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    startIndent: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = if (startIndent) 16.dp else 0.dp)
            .height(1.dp)
            .background(colors.hairline),
    )
}
