package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

data class AlpineChoiceOption(
    val id: String,
    val label: String,
    val supportingText: String? = null,
    val enabled: Boolean = true,
)

/** Modal bottom sheet with drag handle and navigation bar plus IME insets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlpineBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    showClose: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        containerColor = colors.sheetSurface,
        contentColor = colors.textPrimary,
        scrimColor = colors.scrim,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.borderStrong),
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
        ) {
            if (!title.isNullOrBlank() || showClose) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        if (!title.isNullOrBlank()) {
                            AlpineText(title, AlpineTypography.Default.titleLarge, color = colors.textPrimary)
                        }
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            AlpineText(subtitle, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                        }
                    }
                    if (showClose) {
                        AlpineIconButton(
                            onClick = onDismissRequest,
                            contentDescription = stringResource(R.string.alpine_sheet_close),
                            darkTheme = darkTheme,
                        ) {
                            AlpineCloseIcon(it)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            content()
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Inline L3 sheet chrome for previews and screenshot sheets. */
@Composable
fun AlpineBottomSheetContainer(
    modifier: Modifier = Modifier,
    title: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpineL3Surface(colors, shape, fill = colors.sheetSurface, border = colors.borderStrong)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 12.dp)
                .size(width = 36.dp, height = 4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.borderStrong),
        )
        if (!title.isNullOrBlank()) {
            AlpineText(title, AlpineTypography.Default.titleLarge, color = colors.textPrimary)
            Spacer(Modifier.height(12.dp))
        }
        content()
    }
}

/** Filter sheet that uses the same borderless surface2 period pills. */
@Composable
fun AlpineFilterSheet(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    AlpineBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        darkTheme = darkTheme,
        showClose = true,
    ) {
        AlpinePeriodPicker(
            items = options,
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            darkTheme = darkTheme,
        )
    }
}

/** Inline filter sheet chrome for previews and screenshot sheets. */
@Composable
fun AlpineFilterSheetContainer(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    AlpineBottomSheetContainer(modifier = modifier, title = title, darkTheme = darkTheme) {
        AlpinePeriodPicker(
            items = options,
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            darkTheme = darkTheme,
        )
    }
}

/** Single select choice sheet used by dropdowns and settings. */
@Composable
fun AlpineChoiceSheet(
    title: String,
    options: List<AlpineChoiceOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    primaryActionText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    showClose: Boolean = true,
) {
    AlpineBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        darkTheme = darkTheme,
        showClose = showClose,
    ) {
        if (!primaryActionText.isNullOrBlank() && onPrimaryAction != null) {
            AlpinePrimaryButton(
                text = primaryActionText,
                onClick = onPrimaryAction,
                modifier = Modifier.fillMaxWidth(),
                darkTheme = darkTheme,
                showDefaultArrow = false,
            )
            Spacer(Modifier.height(12.dp))
        }
        if (options.isEmpty()) {
            AlpineText(stringResource(R.string.alpine_dropdown_empty), AlpineTypography.Default.bodyMedium, color = alpineColors(darkTheme).textMuted)
        } else {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                options.forEach { option ->
                    AlpineRadioCard(
                        selected = option.id == selectedId,
                        onClick = { if (option.enabled) onSelect(option.id) },
                        title = option.label,
                        supportingText = option.supportingText,
                        enabled = option.enabled,
                        darkTheme = darkTheme,
                    )
                }
            }
        }
    }
}

/** Input dialog with validation and confirm enablement. */
@Composable
fun AlpineInputDialog(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = title,
    confirmText: String = "Save",
    dismissText: String = "Cancel",
    errorText: String? = null,
    supportingText: String? = null,
    confirmEnabled: Boolean = value.isNotBlank() && errorText.isNullOrBlank(),
    darkTheme: Boolean = alpineDarkTheme(),
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    AlpineAlert(
        title = title,
        primaryLabel = confirmText,
        onPrimary = onConfirm,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        secondaryLabel = dismissText,
        onSecondary = onDismissRequest,
        actions = AlpineAlertActions.Two,
        primaryEnabled = confirmEnabled,
        darkTheme = darkTheme,
    ) {
        AlpineTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            isError = !errorText.isNullOrBlank(),
            errorMessage = errorText,
            supportingText = supportingText,
            darkTheme = darkTheme,
        )
        extraContent?.invoke(this)
    }
}

/** Overflow or context menu. */
@Composable
fun AlpinePopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .background(colors.surfaceRaised)
            .border(1.dp, colors.hairline, RoundedCornerShape(12.dp)),
        content = content,
    )
}

@Composable
fun AlpinePopupMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable (Color) -> Unit)? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val tint = when {
        !enabled -> colors.textDisabled
        destructive -> colors.error.fg
        else -> colors.textPrimary
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) { icon(tint) }
            Spacer(Modifier.width(12.dp))
        }
        AlpineText(text, AlpineTypography.Default.bodyLarge, color = tint)
    }
}

/** Shimmer loading placeholder. */
@Composable
fun AlpineSkeleton(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    radius: Dp = 6.dp,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val sweep = if (reduced) {
        0f
    } else {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
            label = "skeleton sweep",
        ).value
    }
    Box(
        modifier
            .clip(RoundedCornerShape(radius))
            .background(colors.surface)
            .drawBehind {
                if (reduced) return@drawBehind
                val band = size.width * 0.40f
                val x = (size.width + band) * sweep - band
                drawRect(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.surface2.copy(alpha = 0.40f),
                            Color.Transparent,
                        ),
                        startX = x,
                        endX = x + band,
                    ),
                )
            },
    )
}

/** Centered empty state with optional action. */
@Composable
fun AlpineEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    illustration: (@Composable () -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (illustration != null) {
            illustration()
        } else {
            AlpineIconWell(size = AlpineIconWellSize.Large, darkTheme = darkTheme) { AlpineSearchIcon(it) }
        }
        AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary, maxLines = 2)
        AlpineText(body, AlpineTypography.Default.bodyMedium, color = colors.textSecondary, maxLines = 3)
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            AlpinePrimaryButton(actionLabel, onAction, darkTheme = darkTheme, showDefaultArrow = false)
        }
    }
}

data class AlpineOnboardingSlide(
    val title: String,
    val body: String,
)

/** Generic onboarding shell with hero card, dots, and skip or next actions. */
@Composable
fun AlpineOnboardingShell(
    slides: List<AlpineOnboardingSlide>,
    currentPage: Int,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    nextLabel: String = if (currentPage >= slides.lastIndex) "Start" else "Next",
    skipLabel: String = "Skip",
) {
    require(slides.isNotEmpty()) { "AlpineOnboardingShell needs at least one slide" }
    val colors = alpineColors(darkTheme)
    val page = currentPage.coerceIn(0, slides.lastIndex)
    val slide = slides[page]
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .border(1.dp, colors.hairline, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.accent.primaryContainer),
            )
            AlpineText(slide.title, AlpineTypography.Default.headline.copy(fontSize = AlpineTypography.Default.titleLarge.fontSize), color = colors.textPrimary)
            AlpineText(slide.body, AlpineTypography.Default.bodyLarge, color = colors.textSecondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            slides.indices.forEach { index ->
                val active = index == page
                Box(
                    Modifier
                        .size(if (active) 10.dp else 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) colors.accent.primary else colors.borderStrong),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AlpineGhostButton(skipLabel, onSkip, darkTheme = darkTheme)
            AlpinePrimaryButton(nextLabel, onNext, darkTheme = darkTheme, showDefaultArrow = false)
        }
    }
}

/** Alias matching the catalog name. */
@Composable
fun AlpineOnboardingSlider(
    slides: List<AlpineOnboardingSlide>,
    currentPage: Int,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) = AlpineOnboardingShell(slides, currentPage, onSkip, onNext, modifier, darkTheme)
