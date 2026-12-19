package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

private val PremiumShape = RoundedCornerShape(16.dp)

/**
 * Highlighted upgrade card. The entire card is one action.
 * [animateGradient] slowly shifts the accent gradient; pass false for a static surface.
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    animateGradient: Boolean = true,
) {
    require(title.isNotBlank()) { "AlpinePremiumCard needs a title" }
    require(actionText.isNotBlank()) { "AlpinePremiumCard needs actionText" }

    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    val focused by interactions.collectIsFocusedAsState()
    val drift = if (animateGradient && enabled) {
        rememberInfiniteTransition(label = "premium").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(40_000, easing = LinearEasing), RepeatMode.Reverse),
            label = "premium drift",
        ).value
    } else {
        0.35f
    }
    val brush = Brush.linearGradient(
        colors = listOf(colors.accent.primary, colors.accent.primaryContainer, colors.accent.primary),
        start = androidx.compose.ui.geometry.Offset(drift * 200f, 0f),
        end = androidx.compose.ui.geometry.Offset(400f + drift * 80f, 280f),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .alpineFocusRing(focused, colors.accent.focus, 16.dp, enabled)
            .clip(PremiumShape)
            .background(brush)
            .border(1.dp, colors.hairline, PremiumShape)
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) icon(Color.White) else AlpineCheckIcon(Color.White)
            }
            Column(Modifier.weight(1f)) {
                if (!eyebrow.isNullOrBlank()) {
                    AlpineText(eyebrow, AlpineTypography.Default.caption, color = Color.White.copy(alpha = 0.86f))
                    Spacer(Modifier.height(4.dp))
                }
                AlpineText(title, AlpineTypography.Default.titleMedium, color = Color.White)
            }
        }
        AlpineText(description, AlpineTypography.Default.bodyMedium, color = Color.White.copy(alpha = 0.90f))
        benefits.filter { it.isNotBlank() }.forEach { benefit ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AlpineCheckIcon(Color.White)
                AlpineText(benefit, AlpineTypography.Default.bodyMedium, color = Color.White)
            }
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            AlpineText(actionText, AlpineTypography.Default.labelLarge, color = colors.accent.primary)
        }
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
                title = "Premium freischalten",
                description = "Ohne Werbung und mit unbegrenzten Dokumentfunktionen.",
                actionText = "Premium ansehen",
                onClick = {},
                eyebrow = "7 Tage kostenlos",
                benefits = listOf("Ruhige Nutzung ohne Werbung", "Unbegrenzte Dokumentfunktionen"),
                darkTheme = dark,
                animateGradient = false,
            )
        }
    }
}
