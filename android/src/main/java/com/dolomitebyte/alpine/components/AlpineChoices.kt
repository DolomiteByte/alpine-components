package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.ui.state.ToggleableState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

private val FieldShape = RoundedCornerShape(12.dp)
private val CardShape = RoundedCornerShape(0.dp)

/** A stable option for [AlpineDropdownField]. IDs must be unique within a dropdown. */
data class AlpineDropdownOption(
    val id: String,
    val label: String,
    val supportingText: String? = null,
    val enabled: Boolean = true,
)

/**
 * An outlined, controlled dropdown. Tapping it opens an Alpine choice sheet.
 * The host owns [selectedId] and updates it in [onSelected].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlpineDropdownField(
    label: String,
    options: List<AlpineDropdownOption>,
    selectedId: String?,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    containerColor: Color? = null,
    primaryActionLabel: String? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
) {
    require(label.isNotBlank()) { "AlpineDropdownField needs a label" }
    require(options.all { it.id.isNotBlank() && it.label.isNotBlank() }) { "Dropdown options need an ID and label" }
    require(options.map { it.id }.distinct().size == options.size) { "Dropdown option IDs must be unique" }
    require((primaryActionLabel == null) == (onPrimaryActionClick == null)) {
        "A dropdown primary action needs both a label and a click handler"
    }
    require(primaryActionLabel == null || primaryActionLabel.isNotBlank()) {
        "A dropdown primary action needs a non-blank label"
    }

    var sheetVisible by remember { mutableStateOf(false) }
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val selectedLabel = options.firstOrNull { it.id == selectedId }?.label
    val displayValue = selectedLabel ?: placeholder ?: stringResource(R.string.alpine_dropdown_placeholder)
    val invalidDescription = stringResource(R.string.alpine_input_invalid)
    val border = when {
        !enabled -> colors.hairline
        isError -> colors.error.fg
        focused -> colors.accent.focus
        else -> colors.borderStrong
    }
    val fill = containerColor ?: if (enabled) colors.surface else colors.surfaceSubtle

    Column(modifier) {
        AlpineText(label, AlpineTypography.Default.labelMedium, color = colors.textSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .alpineFocusRing(focused, colors.accent.focus, 12.dp, enabled)
                .clip(FieldShape)
                .background(fill)
                .border(if (focused || isError) 2.dp else 1.dp, border, FieldShape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactions,
                    indication = ripple(color = colors.accent.focus),
                    role = Role.Button,
                    onClick = { sheetVisible = true },
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics { if (isError) error(errorMessage ?: invalidDescription) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlpineText(
                text = displayValue,
                modifier = Modifier.weight(1f),
                style = AlpineTypography.Default.bodyLarge,
                color = if (selectedLabel == null) colors.textMuted else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AlpineChevron(colors.textMuted)
        }
        if (isError && !errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            AlpineText(errorMessage, AlpineTypography.Default.caption, color = colors.error.fg)
        }
    }

    if (sheetVisible) {
        AlpineChoiceSheet(
            title = label,
            options = options.map { AlpineChoiceOption(it.id, it.label, it.supportingText, it.enabled) },
            selectedId = selectedId,
            onSelect = {
                onSelected(it)
                sheetVisible = false
            },
            onDismissRequest = { sheetVisible = false },
            darkTheme = darkTheme,
            primaryActionText = primaryActionLabel,
            onPrimaryAction = {
                sheetVisible = false
                onPrimaryActionClick?.invoke()
            },
        )
    }
}

/** Standalone radio control. */
@Composable
fun AlpineRadio(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val haptics = rememberAlpineHaptics()
    Box(
        modifier = modifier
            .size(48.dp)
            .alpineFocusRing(focused, colors.accent.focus, 24.dp, enabled)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                interactionSource = interactions,
                indication = ripple(),
                onClick = {
                    haptics.tick()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        AlpineRadioMark(selected, enabled, colors.accent.primary, colors.borderStrong, colors.textDisabled)
    }
}

/** Standalone checkbox control. */
@Composable
fun AlpineCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    indeterminate: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val haptics = rememberAlpineHaptics()
    val invalidDescription = stringResource(R.string.alpine_checkbox_invalid)
    val toggleState = when {
        indeterminate -> ToggleableState.Indeterminate
        checked -> ToggleableState.On
        else -> ToggleableState.Off
    }
    Column {
        Box(
            modifier = modifier
                .size(48.dp)
                .alpineFocusRing(focused, colors.accent.focus, 8.dp, enabled)
                .then(if (isError) Modifier.border(2.dp, Color(0xFFD92D40), RoundedCornerShape(8.dp)) else Modifier)
                .triStateToggleable(
                    state = toggleState,
                    enabled = enabled,
                    role = Role.Checkbox,
                    interactionSource = interactions,
                    indication = ripple(),
                    onClick = {
                        if (isError) haptics.reject() else haptics.tick()
                        onCheckedChange(!checked)
                    },
                )
                .semantics {
                    if (isError) error(errorMessage ?: invalidDescription)
                },
            contentAlignment = Alignment.Center,
        ) {
            AlpineCheckboxMark(
                checked,
                enabled,
                colors.accent.primary,
                colors.accent.onPrimary,
                if (isError) Color(0xFFD92D40) else colors.borderStrong,
                colors.textDisabled,
                indeterminate,
            )
        }
        if (isError && !errorMessage.isNullOrBlank()) {
            AlpineText(errorMessage, AlpineTypography.Default.caption, color = colors.error.fg)
        }
    }
}

/** A single-choice card. Selecting it never clears an already selected value. */
@Composable
fun AlpineRadioCard(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    AlpineChoiceCard(selected, onClick, title, modifier, supportingText, enabled, darkTheme, radio = true)
}

/** A multi-choice card with a checkbox and a controlled checked state. */
@Composable
fun AlpineCheckboxCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    indeterminate: Boolean = false,
) {
    AlpineChoiceCard(
        selected = checked,
        onToggle = { onCheckedChange(!checked) },
        title = title,
        modifier = modifier,
        supportingText = supportingText,
        enabled = enabled,
        darkTheme = darkTheme,
        radio = false,
        indeterminate = indeterminate,
    )
}

/** A heading and evenly spaced choice cards. */
@Composable
fun AlpineSelectionGroup(
    title: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    require(title.isNotBlank()) { "AlpineSelectionGroup needs a title" }
    val colors = alpineColors(darkTheme)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlpineText(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = AlpineTypography.Default.titleMedium,
            color = colors.textPrimary,
        )
        content()
    }
}

/** Filter or selection chip. */
@Composable
fun AlpineFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    showCheck: Boolean = false,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val fill by animateColorAsState(
        when {
            !enabled -> colors.surface
            selected -> colors.accent.primaryContainer
            else -> colors.surface
        },
        tween(if (reduced) AlpineMotion.ReducedMotionMs else 180, easing = AlpineMotion.DecelerateEasing),
        label = "chip fill",
    )
    val border by animateColorAsState(
        when {
            !enabled -> colors.hairline
            selected -> colors.accent.focus
            else -> colors.hairline
        },
        tween(if (reduced) AlpineMotion.ReducedMotionMs else 180, easing = AlpineMotion.DecelerateEasing),
        label = "chip border",
    )
    val content = when {
        !enabled -> colors.textDisabled
        selected -> colors.accent.onPrimaryContainer
        else -> colors.textSecondary
    }
    val dismissDescription = stringResource(R.string.alpine_chip_dismiss)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .defaultMinSize(minHeight = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .alpineFocusRing(focused, colors.accent.focus, 999.dp, enabled)
                .semantics(mergeDescendants = true) {}
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactions,
                    indication = ripple(),
                    onClick = {
                        haptics.tick()
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(fill)
                    .border(1.dp, border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimatedVisibility(
                    visible = showCheck && selected,
                    enter = expandHorizontally(tween(if (reduced) AlpineMotion.ReducedMotionMs else 160)) + fadeIn(),
                    exit = shrinkHorizontally(tween(if (reduced) AlpineMotion.ReducedMotionMs else 160)) + fadeOut(),
                ) {
                    AlpineCheckIcon(content)
                }
                AlpineText(
                    text,
                    AlpineTypography.Default.labelMedium,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        AnimatedVisibility(
            visible = onDismiss != null,
            enter = expandHorizontally(tween(if (reduced) AlpineMotion.ReducedMotionMs else 180)) + fadeIn(),
            exit = shrinkHorizontally(tween(if (reduced) AlpineMotion.ReducedMotionMs else 180)) + fadeOut(),
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .semantics { contentDescription = dismissDescription }
                    .clickable(enabled = enabled, role = Role.Button) {
                        haptics.tick()
                        onDismiss?.invoke()
                    },
                contentAlignment = Alignment.Center,
            ) {
                AlpineCloseIcon(content)
            }
        }
    }
}

@Composable
private fun AlpineChoiceCard(
    selected: Boolean,
    onToggle: () -> Unit,
    title: String,
    modifier: Modifier,
    supportingText: String?,
    enabled: Boolean,
    darkTheme: Boolean,
    radio: Boolean,
    indeterminate: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val fill = Color.Transparent
    val border = if (selected || indeterminate) colors.accent.primary.copy(alpha = 0.75f) else colors.hairline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .background(fill)
            .border(1.dp, border, CardShape)
            .then(
                if (radio) {
                    Modifier.selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onToggle)
                } else {
                    Modifier.triStateToggleable(
                        state = when {
                            indeterminate -> ToggleableState.Indeterminate
                            selected -> ToggleableState.On
                            else -> ToggleableState.Off
                        },
                        enabled = enabled,
                        role = Role.Checkbox,
                        onClick = onToggle,
                    )
                },
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (radio) {
            AlpineRadioMark(selected, enabled, colors.accent.primary, colors.borderStrong, colors.textDisabled)
        } else {
            AlpineCheckboxMark(
                checked = selected,
                enabled = enabled,
                accent = colors.accent.primary,
                onAccent = colors.accent.onPrimary,
                outline = colors.borderStrong,
                disabled = colors.textDisabled,
                indeterminate = indeterminate,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            AlpineText(title, AlpineTypography.Default.titleMedium, color = if (enabled) colors.textPrimary else colors.textDisabled)
            if (!supportingText.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                AlpineText(supportingText, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
            }
        }
    }
}

@Composable
private fun AlpineRadioMark(
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    outline: Color,
    disabled: Color,
) {
    val color = when {
        !enabled -> disabled
        selected -> accent
        else -> outline
    }
    Box(
        Modifier
            .size(20.dp)
            .border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(color))
    }
}

@Composable
private fun AlpineCheckboxMark(
    checked: Boolean,
    enabled: Boolean,
    accent: Color,
    onAccent: Color,
    outline: Color,
    disabled: Color,
    indeterminate: Boolean = false,
) {
    val filled = (checked || indeterminate) && enabled
    val reduced = rememberAlpineReducedMotion()
    val border = when {
        !enabled -> disabled
        filled -> accent
        else -> outline
    }
    val markProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (checked && !indeterminate) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(if (reduced) 0 else 160, easing = com.dolomitebyte.alpine.components.theme.AlpineMotion.DecelerateEasing),
        label = "checkbox path",
    )
    val indeterminateAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (indeterminate) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(if (reduced) 0 else 140),
        label = "checkbox indeterminate",
    )
    Box(
        Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (filled) accent else Color.Transparent)
            .border(1.5.dp, border, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (indeterminateAlpha > 0.01f) {
            Box(
                Modifier
                    .width(10.dp)
                    .height(2.dp)
                    .alpha(indeterminateAlpha)
                    .background(if (enabled) onAccent else disabled),
            )
        }
        if (markProgress > 0.01f) {
            AlpineCheckIcon(
                if (enabled) onAccent else disabled,
                Modifier.scale(0.6f + 0.4f * markProgress).alpha(markProgress),
            )
        }
    }
}

@Preview(name = "Choices light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Choices dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineChoicesPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AlpineSelectionGroup("Dose type", darkTheme = dark) {
                AlpineRadioCard(true, {}, "Regular", supportingText = "Fixed times", darkTheme = dark)
                AlpineRadioCard(false, {}, "As needed", darkTheme = dark)
            }
            AlpineCheckboxCard(true, {}, "Reminders", darkTheme = dark)
        }
    }
}
