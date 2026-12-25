package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

data class AlpinePlan(
    val id: String,
    val title: String,
    val price: String,
    val period: String,
    val badge: String? = null,
    val savings: String? = null,
)

/** Flat selectable plan tile for premium purchase flows. */
@Composable
fun AlpinePlanOption(
    plan: AlpinePlan,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val haptics = rememberAlpineHaptics()
    val borderWidth = if (selected) 1.5.dp else 1.dp
    val borderColor = if (selected) colors.accent.primary else colors.hairline
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .border(borderWidth, borderColor, RoundedCornerShape(0.dp))
            .semantics {
                this.selected = selected
            }
            .clickable(role = Role.RadioButton) {
                haptics.tick()
                onClick()
            }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlpineText(plan.title, AlpineTypography.Default.titleMedium, Modifier.weight(1f), colors.textPrimary)
            if (!plan.badge.isNullOrBlank()) {
                AlpineStatusBadge(plan.badge, darkTheme = darkTheme, tone = AlpineBadgeTone.Accent, size = AlpineBadgeSize.Sm)
            }
        }
        AlpineText(
            plan.price,
            AlpineTypography.Default.titleLarge.withTabularNumbers(),
            color = colors.textPrimary,
        )
        AlpineText(plan.period, AlpineTypography.Default.caption, color = colors.textSecondary)
        if (!plan.savings.isNullOrBlank()) {
            AlpineText(plan.savings, AlpineTypography.Default.caption, color = colors.accent.accentText)
        }
    }
}

/** Reusable premium purchase layout with plans, CTA, and restore action. */
@Composable
fun AlpinePaywall(
    title: String,
    subtitle: String,
    benefits: List<String>,
    plans: List<AlpinePlan>,
    selectedPlanId: String,
    onPlanSelected: (String) -> Unit,
    ctaText: String,
    onCta: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier,
    legalFooter: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val restoreLabel = stringResource(R.string.alpine_paywall_restore)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AlpineText(title, AlpineTypography.Default.headline, color = colors.textPrimary)
        AlpineText(subtitle, AlpineTypography.Default.bodyLarge, color = colors.textSecondary)
        benefits.forEach { benefit ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AlpineCheckIcon(colors.accent.primary)
                AlpineText(benefit, AlpineTypography.Default.bodyMedium, color = colors.textPrimary)
            }
        }
        plans.forEach { plan ->
            AlpinePlanOption(
                plan = plan,
                selected = plan.id == selectedPlanId,
                onClick = { onPlanSelected(plan.id) },
                darkTheme = darkTheme,
            )
        }
        AlpinePrimaryButton(
            text = ctaText,
            onClick = onCta,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            darkTheme = darkTheme,
            showDefaultArrow = false,
            width = AlpineButtonWidth.Full,
        )
        AlpineGhostButton(
            text = restoreLabel,
            onClick = onRestore,
            modifier = Modifier.fillMaxWidth(),
            darkTheme = darkTheme,
            width = AlpineButtonWidth.Full,
        )
        if (!legalFooter.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            AlpineText(legalFooter, AlpineTypography.Default.caption, color = colors.textMuted)
        }
    }
}
