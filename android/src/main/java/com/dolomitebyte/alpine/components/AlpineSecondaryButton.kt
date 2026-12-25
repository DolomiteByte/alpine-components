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
 * Secondary outlined Alpine action. [darkTheme] defaults to the surrounding
 * [AlpineTheme] or the device setting. [loading] replaces trailing content
 * with a spinner and blocks clicks.
 */
@Composable
fun AlpineSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    loading: Boolean = false,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    success: Boolean = false,
    radius: AlpineButtonRadius = AlpineButtonRadius.Default,
    width: AlpineButtonWidth = AlpineButtonWidth.Fit,
    size: AlpineButtonSize = AlpineButtonSize.Md,
) {
    AlpineButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        type = AlpineButtonType.Secondary,
        size = size,
        radius = radius,
        width = width,
        enabled = enabled,
        darkTheme = darkTheme,
        loading = loading,
        success = success,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    )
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
