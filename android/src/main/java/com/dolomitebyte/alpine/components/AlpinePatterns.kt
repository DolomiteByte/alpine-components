package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMoodScale
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.withTabularNumbers

@Composable
fun AlpineToast(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    tone: AlpineSnackbarVariant = AlpineSnackbarVariant.Default,
) = AlpineSnackbar(
    message = message,
    modifier = modifier,
    variant = tone,
    actionText = actionText,
    onAction = onAction,
    darkTheme = darkTheme,
    showIcon = true,
)

@Composable
fun AlpineProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    label: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val fraction by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(AlpineMotion.EmphasizedMs, easing = AlpineMotion.StandardEasing),
        label = "progress fill",
    )
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!label.isNullOrBlank()) {
            AlpineText(label, AlpineTypography.Default.caption, color = colors.textSecondary)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.surfaceElevated),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(4.dp)
                    .background(colors.accent.primary),
            )
        }
    }
}

@Composable
fun AlpineMoodScale(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    labels: List<String> = listOf("Ruhig", "Leicht", "Stabil", "Stark", "Klar"),
) {
    val colors = alpineColors(darkTheme)
    val scale = AlpineMoodScale.of(darkTheme)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlpineText("Stimmung", AlpineTypography.Default.caption, color = colors.textMuted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            scale.forEachIndexed { index, level ->
                val active = selected == level.level
                val fill by animateColorAsState(
                    if (active) level.container else level.container.copy(alpha = 0.30f),
                    tween(AlpineMotion.StandardMs),
                    label = "mood fill",
                )
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(fill)
                            .then(if (active) Modifier.border(1.5.dp, colors.textPrimary, RoundedCornerShape(8.dp)) else Modifier)
                            .clickable(role = Role.Button) { onSelect(level.level) },
                    )
                    Spacer(Modifier.height(4.dp))
                    AlpineText(
                        labels.getOrElse(index) { level.level.toString() },
                        AlpineTypography.Default.caption,
                        color = colors.textMuted,
                    )
                }
            }
        }
    }
}

data class AlpineDateStripDay(
    val weekday: String,
    val day: String,
    val id: String = day,
)

@Composable
fun AlpineDateStrip(
    days: List<AlpineDateStripDay>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        days.forEach { day ->
            val selected = day.id == selectedId
            val fill by animateColorAsState(
                if (selected) colors.accent.primary else Color.Transparent,
                spring(dampingRatio = 0.9f, stiffness = 700f),
                label = "date pill",
            )
            Column(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .clickable(role = Role.Button) { onSelect(day.id) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                AlpineText(
                    day.weekday,
                    AlpineTypography.Default.caption,
                    color = if (selected) colors.accent.onPrimary else colors.textMuted,
                )
                AlpineText(
                    day.day,
                    AlpineTypography.Default.monogram,
                    color = if (selected) colors.accent.onPrimary else colors.textPrimary,
                )
            }
        }
    }
}

@Composable
fun AlpineStepper(
    step: Int,
    total: Int,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    nextLabel: String = "Weiter",
    backLabel: String = "Zurück",
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val done = step >= total
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AlpineProgress(
            progress = if (total <= 0) 0f else step.toFloat() / total.toFloat(),
            label = if (done) "Abgeschlossen  $step / $total" else "Fortschritt  ${((step.toFloat() / total.coerceAtLeast(1)) * 100).toInt()} %",
            darkTheme = darkTheme,
        )
        AlpineStickyActionBar(
            secondaryLabel = backLabel,
            onSecondary = onBack,
            primaryLabel = if (done) "Neu starten" else nextLabel,
            onPrimary = onNext,
            darkTheme = darkTheme,
            applyNavigationBarsInsets = false,
        )
        @Suppress("UNUSED_VARIABLE")
        val unused = colors
    }
}

@Composable
fun AlpineDocumentTile(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    tag: String = "PDF",
    darkTheme: Boolean = alpineDarkTheme(),
    onClick: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpineFlatTile(colors)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(width = 40.dp, height = 52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AlpineText(tag, AlpineTypography.Default.caption, color = colors.textMuted)
        }
        Column(Modifier.weight(1f)) {
            AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
            AlpineText(subtitle, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        }
    }
}

@Composable
fun AlpineAdSlot(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    label: String = "Anzeige  320 x 50 dp",
) {
    val colors = alpineColors(darkTheme)
    Box(
        modifier = modifier
            .width(320.dp)
            .height(50.dp)
            .dashedBorder(colors.borderStrong, 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineText(label, AlpineTypography.Default.caption, color = colors.textMuted)
    }
}

@Composable
fun AlpineProStrip(
    title: String,
    subtitle: String,
    actionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpineFlatTile(colors, border = colors.accent.primary)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
            AlpineText(subtitle, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        }
        Spacer(Modifier.width(12.dp))
        AlpinePrimaryButton(actionText, onClick, darkTheme = darkTheme, showDefaultArrow = false)
    }
}

@Composable
fun AlpineStickyActionBar(
    primaryLabel: String,
    onPrimary: (() -> Unit)?,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    applyNavigationBarsInsets: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .then(
                if (applyNavigationBarsInsets) {
                    Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                } else {
                    Modifier
                },
            ),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!secondaryLabel.isNullOrBlank() && onSecondary != null) {
                AlpineSecondaryButton(secondaryLabel, onSecondary, Modifier.weight(1f), darkTheme = darkTheme)
            }
            if (onPrimary != null) {
                AlpinePrimaryButton(
                    primaryLabel,
                    onPrimary,
                    Modifier.weight(1f),
                    darkTheme = darkTheme,
                    showDefaultArrow = false,
                )
            }
        }
    }
}

@Composable
fun AlpineToggleRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .alpineFlatTile(colors)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlpineToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            label = title,
            supportingText = supportingText,
            enabled = enabled,
            darkTheme = darkTheme,
            modifier = Modifier.weight(1f),
        )
    }
}
