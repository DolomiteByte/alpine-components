package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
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
 * Primary Alpine action. Fill uses the current accent primary color.
 * [darkTheme] defaults to the device setting. [trailingIcon] replaces the optional
 * default chevron. Set [showDefaultArrow] to false to show no trailing icon.
 */
@Composable
fun AlpinePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    loading: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    showDefaultArrow: Boolean = true,
) {
    val colors = alpineColors(darkTheme)
    val interactive = enabled && !loading
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val loadingDescription = stringResource(R.string.alpine_button_loading)
    val fill = when {
        !enabled -> colors.surfaceElevated
        pressed -> colors.accent.primary.copy(alpha = 0.88f)
        else -> colors.accent.primary
    }
    val content = if (enabled) colors.accent.onPrimary else colors.textDisabled

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .heightIn(min = 48.dp)
            .alpineFocusRing(focused, colors.accent.focus, 12.dp, interactive)
            .clip(ButtonShape)
            .background(fill)
            .hoverable(interactionSource = interactions, enabled = interactive)
            .semantics(mergeDescendants = true) {
                if (loading) stateDescription = loadingDescription
            }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.accent.onPrimary),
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
            defaultTrailingIcon = if (showDefaultArrow) {
                { AlpineChevron(content) }
            } else {
                null
            },
        )
    }
}

@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpinePrimaryButtonPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Box(Modifier.padding(24.dp)) {
            AlpinePrimaryButton(text = "Kontakt aufnehmen", onClick = {}, darkTheme = dark)
        }
    }
}
