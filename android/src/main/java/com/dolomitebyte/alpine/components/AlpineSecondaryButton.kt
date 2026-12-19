package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineColors

private val ButtonShape = RoundedCornerShape(12.dp)

/**
 * Secondary outlined Alpine action. [darkTheme] defaults to the device setting.
 * [loading] replaces trailing content with a spinner and blocks clicks.
 */
@Composable
fun AlpineSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    loading: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    val interactive = enabled && !loading
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val loadingDescription = stringResource(R.string.alpine_button_loading)
    val fill = when {
        !enabled -> colors.surface
        pressed -> colors.surfaceElevated
        else -> colors.surface
    }
    val border = if (enabled) colors.borderStrong else colors.hairline
    val content = if (enabled) colors.textPrimary else colors.textDisabled

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .heightIn(min = 48.dp)
            .alpineFocusRing(focused, colors.accent.focus, 12.dp, interactive)
            .clip(ButtonShape)
            .background(fill)
            .border(1.dp, border, ButtonShape)
            .hoverable(interactionSource = interactions, enabled = interactive)
            .semantics(mergeDescendants = true) {
                if (loading) stateDescription = loadingDescription
            }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.textPrimary),
                enabled = interactive,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        AlpineButtonContent(
            text = text,
            color = content,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            loading = loading,
        )
    }
}

@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineSecondaryButtonPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Box(Modifier.padding(24.dp)) {
            AlpineSecondaryButton(text = "Mehr erfahren", onClick = {}, darkTheme = dark)
        }
    }
}
