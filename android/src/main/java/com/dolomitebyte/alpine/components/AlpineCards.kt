package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

private val CardShape = RoundedCornerShape(16.dp)

/** Standard surface card with a uniform hairline. No left accent bar. */
@Composable
fun AlpineCard(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    raised: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val fill = if (raised) colors.surfaceRaised else colors.surface
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(fill)
            .border(1.dp, colors.hairline, CardShape)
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.surface)
            .border(1.dp, colors.hairline, CardShape),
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    leading: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
) {
    AlpineListRow(
        title = title,
        onClick = onClick,
        modifier = modifier
            .clip(CardShape)
            .border(1.dp, alpineColors(darkTheme).hairline, CardShape),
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
    darkTheme: Boolean = isSystemInDarkTheme(),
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
                .heightIn(min = if (compact) 48.dp else 56.dp)
                .background(if (pressed) colors.surfaceElevated else colors.surface)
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
                .padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 12.dp),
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
        if (showDivider) AlpineDivider(darkTheme = darkTheme, startIndent = true)
    }
}

/** Settings row alias for [AlpineListRow]. */
@Composable
fun AlpineSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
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

/** KPI or stat card with a tabular value. */
@Composable
fun AlpineKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    icon: (@Composable () -> Unit)? = null,
    trend: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    AlpineCard(modifier = modifier, darkTheme = darkTheme, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) icon()
            AlpineText(label, AlpineTypography.Default.labelMedium, color = colors.textSecondary)
            Spacer(Modifier.weight(1f))
            if (trend != null) trend()
        }
        AlpineText(
            value,
            AlpineTypography.Default.headline.withTabularNumbers(),
            color = colors.textPrimary,
        )
        if (!supportingText.isNullOrBlank()) {
            AlpineText(supportingText, AlpineTypography.Default.caption, color = colors.textMuted)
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    onClick: (() -> Unit)? = null,
) = AlpineKpiCard(label, value, modifier, supportingText, darkTheme, onClick = onClick)

/** Expandable help or info block. */
@Composable
fun AlpineAccordion(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    AlpineCard(modifier = modifier, darkTheme = darkTheme, onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlpineText(title, AlpineTypography.Default.titleMedium, Modifier.weight(1f), colors.textPrimary)
            AlpineChevron(colors.textMuted)
        }
        if (expanded) {
            AlpineText(body, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                AlpineSecondaryButton(actionLabel, onAction, darkTheme = darkTheme)
            }
        }
    }
}
