package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/** Root top bar. Height is 56 dp plus status bar insets. */
@Composable
fun AlpineTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    scrolled: Boolean = false,
    navigationIcon: (@Composable () -> Unit)? = null,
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
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null) navigationIcon()
            Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                AlpineText(
                    title,
                    AlpineTypography.Default.titleLarge,
                    Modifier.semantics { heading() },
                    colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    AlpineText(subtitle, AlpineTypography.Default.caption, color = colors.textMuted, maxLines = 1)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (scrolled) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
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
    darkTheme: Boolean = isSystemInDarkTheme(),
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
            AlpineIconButton(
                onClick = onNavigateBack,
                contentDescription = if (closeInsteadOfBack) "Close" else "Back",
                darkTheme = darkTheme,
            ) { tint ->
                if (closeInsteadOfBack) AlpineCloseIcon(tint) else AlpineBackIcon(tint)
            }
            AlpineText(
                text = title,
                style = AlpineTypography.Default.titleLarge,
                modifier = Modifier.weight(1f).semantics { heading() },
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, content = actions)
        }
        if (showDivider) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
    }
}

/** Section header in the 24 dp rhythm. */
@Composable
fun AlpineSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 24.dp, bottom = 8.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AlpineText(title, AlpineTypography.Default.labelLarge, color = colors.textPrimary)
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            AlpineText(
                actionLabel,
                AlpineTypography.Default.labelMedium,
                Modifier.clickable(onClick = onAction),
                colors.accent.accentText,
            )
        }
    }
}

/** 1 dp hairline divider. */
@Composable
fun AlpineDivider(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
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
