package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

/** Standard flat tile card. Transparent on canvas, 0 dp corners, 1 dp hairline. */
@Composable
fun AlpineCard(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    raised: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val fill = if (raised) colors.surface else Color.Transparent
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpineFlatTile(colors, fill = fill)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** Grouped list container with internal hairline dividers. */
@Composable
fun AlpineGroupedListCard(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpineFlatTile(colors),
        content = content,
    )
}

/** Quiet action or link card. Uniform hairline, no left accent bar. */
@Composable
fun AlpineActionCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    leading: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
) {
    AlpineListRow(
        title = title,
        onClick = onClick,
        modifier = modifier.alpineFlatTile(alpineColors(darkTheme)),
        subtitle = subtitle,
        darkTheme = darkTheme,
        leading = leading,
        showChevron = showChevron,
        showDivider = false,
    )
}

/** Universal list row for settings, menus, and navigation. */
@Composable
fun AlpineListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = onClick != null,
    compact: Boolean = false,
    showDivider: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (compact) 52.dp else 60.dp)
                .background(if (pressed) colors.surfaceElevated.copy(alpha = 0.45f) else Color.Transparent)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactions,
                            indication = ripple(color = colors.textPrimary),
                            role = Role.Button,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 20.dp, vertical = if (compact) 8.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    AlpineText(subtitle, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            } else if (showChevron) {
                AlpineChevron(colors.textMuted)
            }
        }
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 64.dp)
                    .height(1.dp)
                    .background(colors.hairline),
            )
        }
    }
}

/** Settings row alias for [AlpineListRow]. */
@Composable
fun AlpineSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = onClick != null,
) = AlpineListRow(
    title = title,
    modifier = modifier,
    subtitle = subtitle,
    onClick = onClick,
    darkTheme = darkTheme,
    leading = leading,
    trailing = trailing,
    showChevron = showChevron,
    showDivider = true,
)

/** Compact settings row with a trailing value and chevron. */
@Composable
fun AlpineRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    AlpineListRow(
        title = title,
        modifier = modifier,
        onClick = onClick,
        darkTheme = darkTheme,
        compact = compact,
        showChevron = onClick != null,
        trailing = if (!value.isNullOrBlank()) {
            {
                AlpineText(value, AlpineTypography.Default.bodyMedium.withTabularNumbers(), color = colors.textMuted)
            }
        } else {
            null
        },
    )
}

/** KPI or stat card with a tabular value. */
@Composable
fun AlpineKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    icon: (@Composable () -> Unit)? = null,
    trend: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    large: Boolean = false,
    enterIndex: Int = 0,
) {
    val colors = alpineColors(darkTheme)
    AlpineCard(modifier = modifier.alpineEnter(enterIndex), darkTheme = darkTheme, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) icon()
            AlpineText(label.uppercase(), AlpineTypography.Default.caption, color = colors.textMuted)
            Spacer(Modifier.weight(1f))
            if (trend != null) trend()
        }
        AlpineCountUp(
            value = value,
            size = AlpineCountUpSize.Kpi,
            darkTheme = darkTheme,
            countUp = false,
        )
        if (!supportingText.isNullOrBlank()) {
            AlpineText(
                supportingText,
                AlpineTypography.Default.caption,
                color = if (large) colors.success.fg else colors.accent.accentText,
            )
        }
    }
}

/** Alias for [AlpineKpiCard]. */
@Composable
fun AlpineStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    onClick: (() -> Unit)? = null,
) = AlpineKpiCard(label, value, modifier, supportingText, darkTheme, onClick = onClick)

/** Expandable help or info block. */
@Composable
fun AlpineAccordion(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    val chevronRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(AlpineMotion.StandardMs, easing = AlpineMotion.StandardEasing),
        label = "accordion chevron",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpineFlatTile(colors)
            .clickable(role = Role.Button) { expanded = !expanded }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlpineText(title, AlpineTypography.Default.titleMedium, Modifier.weight(1f), colors.textPrimary)
            AlpineChevron(colors.textMuted, Modifier.rotate(chevronRotation))
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(AlpineMotion.EmphasizedMs, easing = AlpineMotion.DecelerateEasing)) +
                fadeIn(tween(AlpineMotion.StandardMs)),
            exit = shrinkVertically(tween(AlpineMotion.StandardMs, easing = AlpineMotion.AccelerateEasing)) +
                fadeOut(tween(AlpineMotion.QuickMs)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AlpineText(body, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                if (!actionLabel.isNullOrBlank() && onAction != null) {
                    AlpineSecondaryButton(actionLabel, onAction, darkTheme = darkTheme)
                }
            }
        }
    }
}
