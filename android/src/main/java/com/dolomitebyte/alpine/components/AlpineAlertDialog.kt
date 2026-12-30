package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

private val DialogShape = RoundedCornerShape(16.dp)
private val LocalDialogDarkTheme = staticCompositionLocalOf<Boolean?> { null }

/**
 * A modal Alpine dialog. The caller owns visibility and updates it in [onDismissRequest].
 * Action buttons stack vertically when the font scale is 130% or higher, or when the
 * dialog is narrower than 340 dp.
 */
@Deprecated("Use AlpineAlert. AlpineAlertDialog follows the retired 6:42 dialog.")
@Composable
fun AlpineAlertDialog(
    title: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    primaryActionEnabled: Boolean = true,
    primaryActionLoading: Boolean = false,
    secondaryActionEnabled: Boolean = true,
    secondaryActionLoading: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    destructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlpineAlert(
        title = title,
        body = null,
        primaryLabel = primaryActionText,
        onPrimary = onPrimaryAction,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        secondaryLabel = secondaryActionText,
        onSecondary = onSecondaryAction,
        actions = if (secondaryActionText == null) AlpineAlertActions.One else AlpineAlertActions.Stacked,
        tone = if (destructive) AlpineAlertTone.Destructive else AlpineAlertTone.Default,
        close = true,
        darkTheme = darkTheme,
        primaryEnabled = primaryActionEnabled && !primaryActionLoading,
        content = content,
    )
}

/** L3 modal dialog alias for Alpine v2-alpha. */
@Deprecated("Use AlpineAlert. AlpineModalDialog follows the retired 88:367 dialog.")
@Composable
fun AlpineModalDialog(
    title: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    destructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) = AlpineAlertDialog(
    title = title,
    primaryActionText = primaryActionText,
    onPrimaryAction = onPrimaryAction,
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    secondaryActionText = secondaryActionText,
    onSecondaryAction = onSecondaryAction,
    darkTheme = darkTheme,
    destructive = destructive,
    content = content,
)

/** Alias matching the Alpine v1.0 catalog name. */
@Deprecated("Use AlpineAlert.")
@Composable
fun AlpineDialog(
    title: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    primaryActionEnabled: Boolean = true,
    primaryActionLoading: Boolean = false,
    secondaryActionEnabled: Boolean = true,
    secondaryActionLoading: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    destructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) = AlpineAlertDialog(
    title = title,
    primaryActionText = primaryActionText,
    onPrimaryAction = onPrimaryAction,
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    secondaryActionText = secondaryActionText,
    onSecondaryAction = onSecondaryAction,
    primaryActionEnabled = primaryActionEnabled,
    primaryActionLoading = primaryActionLoading,
    secondaryActionEnabled = secondaryActionEnabled,
    secondaryActionLoading = secondaryActionLoading,
    darkTheme = darkTheme,
    destructive = destructive,
    content = content,
)

/** The reusable dialog panel for custom overlays and Compose previews. */
@Composable
fun AlpineAlertDialogContainer(
    title: String,
    primaryActionText: String,
    onPrimaryAction: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    primaryActionEnabled: Boolean = true,
    primaryActionLoading: Boolean = false,
    secondaryActionEnabled: Boolean = true,
    secondaryActionLoading: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
    destructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    require(
        (secondaryActionText == null && onSecondaryAction == null) ||
            (!secondaryActionText.isNullOrBlank() && onSecondaryAction != null),
    ) {
        "Provide both secondaryActionText and onSecondaryAction, or neither"
    }

    val colors = alpineColors(darkTheme)
    val maxHeight = (LocalConfiguration.current.screenHeightDp.dp - 48.dp).coerceAtLeast(240.dp)
    val fontScale = LocalDensity.current.fontScale

    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .alpineL3Surface(colors, DialogShape, fill = colors.sheetSurface, border = colors.borderStrong)
            .padding(24.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            AlpineText(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp, end = 12.dp)
                    .semantics { heading() },
                style = AlpineTypography.Default.titleLarge,
                color = colors.textPrimary,
            )
            AlpineDialogCloseButton(onClick = onClose, darkTheme = darkTheme)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(top = 16.dp, bottom = 24.dp),
        ) {
            CompositionLocalProvider(LocalDialogDarkTheme provides darkTheme) {
                content()
            }
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = alpineDialogActionsStacked(fontScale, maxWidth.value)
            if (secondaryActionText != null && !stacked) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AlpineSecondaryButton(
                        text = secondaryActionText,
                        onClick = onSecondaryAction!!,
                        modifier = Modifier.weight(1f),
                        enabled = secondaryActionEnabled,
                        loading = secondaryActionLoading,
                        darkTheme = darkTheme,
                    )
                    if (destructive) {
                        AlpineDestructiveButton(
                            text = primaryActionText,
                            onClick = onPrimaryAction,
                            modifier = Modifier.weight(1f),
                            enabled = primaryActionEnabled,
                            loading = primaryActionLoading,
                            darkTheme = darkTheme,
                        )
                    } else {
                        AlpinePrimaryButton(
                            text = primaryActionText,
                            onClick = onPrimaryAction,
                            modifier = Modifier.weight(1f),
                            enabled = primaryActionEnabled,
                            loading = primaryActionLoading,
                            showDefaultArrow = false,
                            darkTheme = darkTheme,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (destructive) {
                        AlpineDestructiveButton(
                            text = primaryActionText,
                            onClick = onPrimaryAction,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = primaryActionEnabled,
                            loading = primaryActionLoading,
                            darkTheme = darkTheme,
                        )
                    } else {
                        AlpinePrimaryButton(
                            text = primaryActionText,
                            onClick = onPrimaryAction,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = primaryActionEnabled,
                            loading = primaryActionLoading,
                            showDefaultArrow = false,
                            darkTheme = darkTheme,
                        )
                    }
                    if (secondaryActionText != null) {
                        AlpineSecondaryButton(
                            text = secondaryActionText,
                            onClick = onSecondaryAction!!,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = secondaryActionEnabled,
                            loading = secondaryActionLoading,
                            darkTheme = darkTheme,
                        )
                    }
                }
            }
        }
    }
}

/** Body copy with the dialog type and light or dark colors. */
@Composable
fun AlpineAlertDialogText(
    text: String,
    modifier: Modifier = Modifier,
    darkTheme: Boolean? = null,
) {
    val useDarkTheme = darkTheme ?: LocalDialogDarkTheme.current ?: isSystemInDarkTheme()
    val colors = alpineColors(useDarkTheme)
    AlpineText(
        text = text,
        modifier = modifier,
        style = AlpineTypography.Default.bodyLarge,
        color = colors.textSecondary,
    )
}

@Composable
private fun AlpineDialogCloseButton(onClick: () -> Unit, darkTheme: Boolean) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val closeLabel = stringResource(R.string.alpine_dialog_close)

    Box(
        modifier = Modifier
            .size(48.dp)
            .alpineFocusRing(focused, colors.accent.focus, 24.dp)
            .clip(CircleShape)
            .semantics { contentDescription = closeLabel }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.accent.focus),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AlpineCloseIcon(colors.textPrimary)
    }
}

@Preview(name = "Alert dialog light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Alert dialog dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineAlertDialogPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Box(Modifier.padding(16.dp)) {
            AlpineAlertDialogContainer(
                title = "Änderungen speichern?",
                primaryActionText = "Speichern",
                onPrimaryAction = {},
                secondaryActionText = stringResource(R.string.alpine_dialog_cancel),
                onSecondaryAction = {},
                onClose = {},
                darkTheme = dark,
            ) {
                AlpineAlertDialogText("Deine Änderungen werden übernommen und sind sofort sichtbar.")
            }
        }
    }
}
