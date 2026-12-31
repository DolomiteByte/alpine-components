package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * Opaque bottom banner slot. Sits on the canvas above the bottom tabs,
 * with a 1 dp top hairline, a 48 dp label row, and no overlap with content.
 */
@Composable
fun AlpineAdBannerSlot(
    label: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    horizontalInset: androidx.compose.ui.unit.Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .testTag("alpine_ad_banner_slot"),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.hairline)
                .testTag("alpine_ad_banner_hairline"),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = horizontalInset, end = horizontalInset, top = 6.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlpineText(
                    label,
                    AlpineTypography.Default.bodyMedium.copy(fontSize = 10.5.sp),
                    Modifier.weight(1f),
                    colors.textMuted,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 4.dp)
                        .testTag("alpine_ad_banner_action"),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    AlpineText(
                        actionLabel,
                        AlpineTypography.Default.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                        ),
                        color = colors.accent.accentText,
                        maxLines = 1,
                    )
                }
            }
            content()
        }
    }
}

/** Four-segment day progress. Filled segments use the accent, the rest the hairline. */
@Composable
fun AlpineSegmentedProgress(
    filled: Int,
    modifier: Modifier = Modifier,
    segments: Int = 4,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val count = segments.coerceAtLeast(1)
    val done = filled.coerceIn(0, count)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .testTag("alpine_segmented_progress"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < done) colors.accent.accentText else colors.hairline),
            )
        }
    }
}

/**
 * Flat due-dose tile. Secondary actions stack when the font scale is at least 130 %.
 */
@Composable
fun DueNowTile(
    title: String,
    countLabel: String,
    medicationLine: String,
    statusLine: String,
    confirmLabel: String,
    snoozeLabel: String,
    skipLabel: String,
    onConfirm: () -> Unit,
    onSnooze: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    confirmEnabled: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    val stacked = LocalDensity.current.fontScale >= 1.3f
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("due_now_tile"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AlpineText(
                title,
                AlpineTypography.Default.titleMedium.copy(
                    fontFamily = AlpineSpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                ),
                Modifier.weight(1f),
                colors.textPrimary,
                maxLines = 1,
            )
            AlpineText(
                countLabel,
                AlpineTypography.Default.titleMedium.copy(
                    fontFamily = AlpineSpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
                color = colors.textMuted,
                maxLines = 1,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .border(2.dp, colors.accent.accentText, RoundedCornerShape(999.dp)),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AlpineText(
                    medicationLine,
                    AlpineTypography.Default.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 2,
                )
                AlpineText(
                    statusLine,
                    AlpineTypography.Default.bodyMedium.copy(fontSize = 13.sp),
                    color = colors.accent.accentText,
                    maxLines = 1,
                )
            }
        }
        DueNowAction(
            label = confirmLabel,
            onClick = onConfirm,
            enabled = confirmEnabled,
            primary = true,
            darkTheme = darkTheme,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("inline_confirm_dose"),
            leadingCheck = true,
        )
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DueNowAction(snoozeLabel, onSnooze, true, false, darkTheme, Modifier.fillMaxWidth().testTag("inline_snooze_dose"))
                DueNowAction(skipLabel, onSkip, true, false, darkTheme, Modifier.fillMaxWidth().testTag("inline_skip_dose"))
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DueNowAction(snoozeLabel, onSnooze, true, false, darkTheme, Modifier.weight(1f).testTag("inline_snooze_dose"))
                DueNowAction(skipLabel, onSkip, true, false, darkTheme, Modifier.weight(1f).testTag("inline_skip_dose"))
            }
        }
    }
}

@Composable
private fun DueNowAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    primary: Boolean,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    leadingCheck: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val fill = if (primary) colors.accent.primary else colors.surface
    val ink = if (primary) Color.White else colors.textPrimary
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(fill)
            .then(
                if (primary) Modifier else Modifier.border(1.dp, colors.borderStrong, RoundedCornerShape(12.dp)),
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingCheck) {
            AlpineCheckIcon(ink, Modifier.padding(end = 8.dp).size(18.dp))
        }
        AlpineText(
            label,
            AlpineTypography.Default.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            color = ink,
            maxLines = 1,
        )
    }
}

/**
 * Calm five-step scale. Selected fill uses the accent. The scale never uses red.
 */
@Composable
fun AlpineMoodScalePicker(
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    labels: List<String> = listOf("1", "2", "3", "4", "5"),
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("alpine_mood_scale"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val value = index + 1
            val isSelected = selected == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) colors.accent.primary else colors.surface)
                    .border(
                        1.dp,
                        if (isSelected) colors.accent.primary else colors.hairline,
                        RoundedCornerShape(12.dp),
                    )
                    .clickable(role = Role.RadioButton, onClick = { onSelect(value) })
                    .semantics { this.selected = isSelected }
                    .testTag("alpine_mood_scale_$value"),
                contentAlignment = Alignment.Center,
            ) {
                AlpineText(
                    label,
                    AlpineTypography.Default.titleMedium.copy(
                        fontFamily = AlpineSpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    ),
                    color = if (isSelected) Color.White else colors.textPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(name = "Banner dark", showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390)
@Preview(name = "Banner light", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 390)
@Composable
private fun AlpineAdBannerSlotPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineAdBannerSlot(
            label = "Werbung",
            actionLabel = "Werbefrei mit DolomiteByte Pro",
            onAction = {},
            darkTheme = dark,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, alpineColors(dark).hairline)
                    .background(alpineColors(dark).surface),
            )
        }
    }
}

@Preview(name = "Due now dark", showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 390)
@Preview(name = "Due now light", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 390)
@Composable
private fun DueNowTilePreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.background(alpineColors(dark).bg)) {
            AlpineSegmentedProgress(filled = 1, darkTheme = dark, modifier = Modifier.padding(20.dp))
            DueNowTile(
                title = "Jetzt fällig",
                countLabel = "4",
                medicationLine = "Desloratadin 5 mg, 1 Tablette",
                statusLine = "Jetzt fällig · 08:00",
                confirmLabel = "Genommen",
                snoozeLabel = "30 Min. später",
                skipLabel = "Überspringen",
                onConfirm = {},
                onSnooze = {},
                onSkip = {},
                darkTheme = dark,
            )
            AlpineMoodScalePicker(selected = 4, onSelect = {}, darkTheme = dark, modifier = Modifier.padding(20.dp))
        }
    }
}
