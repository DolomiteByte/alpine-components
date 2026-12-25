package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/**
 * Flat premium tile. Transparent on canvas, 0 dp corners, cobalt hairline.
 * [animateGradient] is kept for source compatibility and is ignored in v2-alpha.
 */
@Composable
fun AlpinePremiumCard(
    title: String,
    description: String,
    actionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    benefits: List<String> = emptyList(),
    icon: (@Composable (Color) -> Unit)? = null,
    enabled: Boolean = true,
    darkTheme: Boolean = alpineDarkTheme(),
    animateGradient: Boolean = true,
) {
    require(title.isNotBlank()) { "AlpinePremiumCard needs a title" }
    require(actionText.isNotBlank()) { "AlpinePremiumCard needs actionText" }

    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    @Suppress("UNUSED_VARIABLE")
    val unusedMotion = animateGradient

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .alpineFocusRing(focused, colors.accent.focus, 0.dp, enabled)
            .alpineFlatTile(colors, border = colors.accent.primary.copy(alpha = if (colors.dark) 0.70f else 0.55f))
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.accent.primary),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (icon != null) {
                AlpineIconWell(tone = AlpineIconWellTone.Accent, darkTheme = darkTheme) { icon(it) }
            }
            Column(Modifier.weight(1f)) {
                if (!eyebrow.isNullOrBlank()) {
                    AlpineText(eyebrow.uppercase(), AlpineTypography.Default.caption, color = colors.accent.accentText)
                    Spacer(Modifier.height(4.dp))
                }
                AlpineText(title, AlpineTypography.Default.titleLarge, color = colors.textPrimary)
            }
        }
        AlpineText(description, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        benefits.filter { it.isNotBlank() }.forEach { benefit ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AlpineCheckIcon(colors.accent.accentText)
                AlpineText(benefit, AlpineTypography.Default.bodyMedium, color = colors.textPrimary)
            }
        }
        AlpineText(actionText, AlpineTypography.Default.labelLarge, color = colors.accent.accentText)
    }
}

@Preview(name = "Premium light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Premium dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpinePremiumCardPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Box(Modifier.padding(16.dp)) {
            AlpinePremiumCard(
                title = "Unlock Unlimited History",
                description = "Encrypted cloud backup, PDF reports and zero ads.",
                actionText = "Premium ansehen",
                onClick = {},
                eyebrow = "THERABUDDY PRO",
                darkTheme = dark,
                animateGradient = false,
            )
        }
    }
}
