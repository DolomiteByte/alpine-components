package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

private val FieldShape = RoundedCornerShape(12.dp)
internal const val AlpineInputFieldTag = "alpine-input-field"
internal const val AlpineInputPlaceholderTag = "alpine-input-placeholder"
internal const val AlpineInputLabelTag = "alpine-input-label"
internal const val AlpineInputLeadingTag = "alpine-input-leading"
internal const val AlpineInputTrailingTag = "alpine-input-trailing"

/** A single-line outlined Alpine text field. */
@Composable
fun AlpineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    supportingText: String? = null,
) {
    AlpineInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        errorMessage = errorMessage,
        darkTheme = darkTheme,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        multiline = false,
        minLines = 1,
        supportingText = supportingText,
    )
}

/** The same field with an email keyboard and a Next IME action by default. */
@Composable
fun AlpineEmailField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
) {
    AlpineInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        errorMessage = errorMessage,
        darkTheme = darkTheme,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = imeAction),
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        multiline = false,
        minLines = 1,
    )
}

/** An integer or decimal input with a numeric keyboard and optional plus/minus stepper. */
@Composable
fun AlpineNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    allowDecimal: Boolean = false,
    allowNegative: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    supportingText: String? = null,
    onDecrement: (() -> Unit)? = null,
    onIncrement: (() -> Unit)? = null,
) {
    val stepper = onDecrement != null || onIncrement != null
    AlpineInputField(
        value = value,
        onValueChange = { candidate ->
            if (isValidAlpineNumberInput(candidate, allowDecimal, allowNegative)) onValueChange(candidate)
        },
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        errorMessage = errorMessage,
        darkTheme = darkTheme,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = imeAction,
        ),
        keyboardActions = keyboardActions,
        leadingIcon = if (stepper) {
            { tint ->
                AlpineStepperButton(enabled && onDecrement != null, tint, decrement = true) {
                    onDecrement?.invoke()
                }
            }
        } else {
            leadingIcon
        },
        trailingIcon = if (stepper) {
            { tint ->
                AlpineStepperButton(enabled && onIncrement != null, tint, decrement = false) {
                    onIncrement?.invoke()
                }
            }
        } else {
            trailingIcon
        },
        multiline = false,
        minLines = 1,
        supportingText = supportingText,
    )
}

/** A masked input with a built-in, accessible show/hide button. */
@Composable
fun AlpinePasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    AlpineInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        errorMessage = errorMessage,
        darkTheme = darkTheme,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        trailingAction = { tint ->
            AlpinePasswordVisibilityButton(
                visible = passwordVisible,
                enabled = enabled,
                tint = tint,
                onClick = { passwordVisible = !passwordVisible },
            )
        },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation('*'),
        multiline = false,
        minLines = 1,
    )
}

/** A multiline outlined Alpine text area. */
@Composable
fun AlpineTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    minLines: Int = 5,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
) {
    AlpineInputField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        errorMessage = errorMessage,
        darkTheme = darkTheme,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        multiline = true,
        minLines = minLines,
    )
}

@Composable
internal fun AlpineInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String?,
    modifier: Modifier,
    placeholder: String,
    enabled: Boolean,
    readOnly: Boolean,
    isError: Boolean,
    errorMessage: String?,
    darkTheme: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    trailingAction: (@Composable (Color) -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    multiline: Boolean,
    minLines: Int,
    supportingText: String? = null,
    pill: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val invalidDescription = stringResource(R.string.alpine_input_invalid)
    val visibleLabel = alpineVisibleInputLabel(label)
    val accessibleName = visibleLabel ?: placeholder.takeIf { it.isNotBlank() }.orEmpty()
    val borderColor = when {
        !enabled -> colors.hairline
        isError -> colors.error.fg
        focused -> colors.accent.focus
        else -> colors.borderStrong
    }
    val borderWidth = if ((focused && enabled) || isError) 2.dp else 1.dp
    val fill = if (enabled) colors.surface else colors.surfaceSubtle
    val textColor = if (enabled) colors.textPrimary else colors.textDisabled
    val labelColor = when {
        isError -> colors.error.fg
        focused && enabled -> colors.accent.accentText
        else -> colors.textSecondary
    }
    val fieldMinHeight = if (multiline) (minLines * 22 + 24).dp.coerceAtLeast(136.dp) else 56.dp
    val textAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart

    Column(modifier = modifier) {
        if (visibleLabel != null) {
            AlpineText(
                text = visibleLabel,
                modifier = Modifier.testTag(AlpineInputLabelTag),
                style = AlpineTypography.Default.labelMedium,
                color = labelColor,
            )
            Spacer(Modifier.height(6.dp))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = fieldMinHeight)
                .testTag(AlpineInputFieldTag)
                .semantics {
                    if (accessibleName.isNotBlank()) contentDescription = accessibleName
                    if (isError) error(errorMessage ?: invalidDescription)
                },
            enabled = enabled,
            readOnly = readOnly,
            textStyle = AlpineTypography.Default.bodyLarge.copy(color = textColor),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = !multiline,
            minLines = if (multiline) minLines else 1,
            visualTransformation = visualTransformation,
            cursorBrush = SolidColor(colors.accent.focus),
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = fieldMinHeight)
                        .clip(if (pill) RoundedCornerShape(999.dp) else FieldShape)
                        .background(fill)
                        .border(borderWidth, borderColor, if (pill) RoundedCornerShape(999.dp) else FieldShape)
                        .padding(
                            horizontal = 16.dp,
                            vertical = if (multiline) 12.dp else 4.dp,
                        ),
                    verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .testTag(AlpineInputLeadingTag),
                            contentAlignment = Alignment.Center,
                        ) { leadingIcon(colors.textSecondary) }
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (multiline) {
                                    Modifier.defaultMinSize(minHeight = (minLines * 22).dp)
                                } else {
                                    Modifier.wrapContentHeight(Alignment.CenterVertically)
                                },
                            ),
                        contentAlignment = textAlignment,
                    ) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            AlpineText(
                                text = placeholder,
                                modifier = Modifier.testTag(AlpineInputPlaceholderTag),
                                style = AlpineTypography.Default.bodyLarge,
                                color = colors.textMuted,
                            )
                        }
                        Box(
                            modifier = if (multiline) {
                                Modifier.fillMaxWidth()
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(Alignment.CenterVertically)
                            },
                            contentAlignment = textAlignment,
                        ) {
                            innerTextField()
                        }
                    }
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(20.dp)
                                .testTag(AlpineInputTrailingTag),
                            contentAlignment = Alignment.Center,
                        ) { trailingIcon(colors.textSecondary) }
                    }
                    if (trailingAction != null) trailingAction(colors.textSecondary)
                }
            },
        )
        val helper = when {
            isError && !errorMessage.isNullOrBlank() -> errorMessage
            !supportingText.isNullOrBlank() -> supportingText
            else -> null
        }
        if (helper != null) {
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isError) {
                    AlpineWarningIcon(colors.error.fg)
                    Spacer(Modifier.width(4.dp))
                }
                AlpineText(
                    text = helper,
                    style = AlpineTypography.Default.caption,
                    color = if (isError) colors.error.fg else colors.textMuted,
                )
            }
        }
    }
}

@Composable
private fun AlpineStepperButton(
    enabled: Boolean,
    tint: Color,
    decrement: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (decrement) AlpineMinusIcon(tint) else AlpinePlusIcon(tint)
    }
}

@Composable
private fun AlpinePasswordVisibilityButton(
    visible: Boolean,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val description = stringResource(
        if (visible) R.string.alpine_password_hide else R.string.alpine_password_show,
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = tint),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp).clearAndSetSemantics {}) {
            val unit = size.minDimension / 24f
            val outline = Path().apply {
                moveTo(2f * unit, 12f * unit)
                cubicTo(4.7f * unit, 8.2f * unit, 8.2f * unit, 6f * unit, 12f * unit, 6f * unit)
                cubicTo(15.8f * unit, 6f * unit, 19.3f * unit, 8.2f * unit, 22f * unit, 12f * unit)
                cubicTo(19.3f * unit, 15.8f * unit, 15.8f * unit, 18f * unit, 12f * unit, 18f * unit)
                cubicTo(8.2f * unit, 18f * unit, 4.7f * unit, 15.8f * unit, 2f * unit, 12f * unit)
                close()
            }
            val stroke = Stroke(width = 1.8f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(outline, tint, style = stroke)
            drawCircle(tint, radius = 2.8f * unit, center = androidx.compose.ui.geometry.Offset(12f * unit, 12f * unit), style = stroke)
            if (visible) {
                drawLine(
                    color = tint,
                    start = androidx.compose.ui.geometry.Offset(3f * unit, 3f * unit),
                    end = androidx.compose.ui.geometry.Offset(21f * unit, 21f * unit),
                    strokeWidth = 1.8f * unit,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Preview(name = "Inputs light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Inputs dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineInputsPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AlpineTextField("", {}, "Name", placeholder = "Dein Name", darkTheme = dark)
            AlpineEmailField("name@beispiel.de", {}, "Email", darkTheme = dark)
            AlpineNumberField("12,5", {}, "Betrag", allowDecimal = true, allowNegative = true, darkTheme = dark)
            AlpinePasswordField("Alpine2026!", {}, "Passwort", darkTheme = dark)
            AlpineTextArea("", {}, "Nachricht", placeholder = "Erzähl uns von deinem Vorhaben", darkTheme = dark)
        }
    }
}
