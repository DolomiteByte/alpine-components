package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * Primary Alpine action. Fill uses the current accent primary color.
 * [darkTheme] defaults to the surrounding [AlpineTheme] or the device setting.
 * [trailingIcon] replaces the optional default chevron. Set [showDefaultArrow]
 * to false to show no trailing icon.
 */
@Composable
fun AlpinePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    loading: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    showDefaultArrow: Boolean = true,
    success: Boolean = false,
    radius: AlpineButtonRadius = AlpineButtonRadius.Default,
    width: AlpineButtonWidth = AlpineButtonWidth.Fit,
    size: AlpineButtonSize = AlpineButtonSize.Md,
) {
    AlpineButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        type = AlpineButtonType.Primary,
        size = size,
        radius = radius,
        width = width,
        enabled = enabled,
        darkTheme = darkTheme,
        loading = loading,
        success = success,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon ?: if (showDefaultArrow) {
            { tint -> AlpineChevron(tint) }
        } else {
            null
        },
    )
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
