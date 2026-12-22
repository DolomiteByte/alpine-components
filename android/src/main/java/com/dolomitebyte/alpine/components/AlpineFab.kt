package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/**
 * A floating Alpine action with an icon, text, or both.
 * Pass [contentDescription] for icon-only actions.
 */
@Composable
fun AlpineFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: (@Composable (Color) -> Unit)? = null,
    contentDescription: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val label = text?.takeIf { it.isNotBlank() }
    require(label != null || icon != null) { "AlpineFab needs text or an icon" }
    val accessibleLabel = contentDescription?.takeIf { it.isNotBlank() } ?: label
    require(accessibleLabel != null) { "Icon-only AlpineFab needs a contentDescription" }

    val colors = alpineColors(darkTheme)
    val compact = label == null
    val shape = RoundedCornerShape(16.dp)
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
            .defaultMinSize(minWidth = if (compact) 56.dp else 0.dp, minHeight = 56.dp)
            .heightIn(min = 56.dp)
            .alpineFocusRing(focused, colors.accent.focus, 16.dp, interactive)
            .clip(shape)
            .background(fill)
            .semantics(mergeDescendants = true) {
                this.contentDescription = accessibleLabel
                if (loading) stateDescription = loadingDescription
            }
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.accent.onPrimary),
                enabled = interactive,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = if (compact) 0.dp else 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                loading -> AlpineButtonLoadingIndicator(content)
                icon != null -> Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { icon(content) }
            }
            if (label != null) {
                AlpineText(label, AlpineTypography.Default.labelLarge, color = content)
            }
        }
    }
}

/**
 * Draws [content] and floats [fab] above it. Safe drawing insets are applied to the
 * FAB layer by default.
 */
@Composable
fun AlpineFabOverlay(
    fab: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.BottomEnd,
    edgePadding: PaddingValues = PaddingValues(16.dp),
    offset: DpOffset = DpOffset.Zero,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxSize()) {
        content()
        Box(Modifier.matchParentSize().windowInsetsPadding(windowInsets)) {
            Box(
                modifier = Modifier
                    .align(alignment)
                    .padding(edgePadding)
                    .offset(x = offset.x, y = offset.y),
            ) {
                fab()
            }
        }
    }
}

@Preview(name = "FABs light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "FABs dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineFabPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AlpineFab(onClick = {}, icon = { AlpinePlusIcon(it) }, contentDescription = "Add", darkTheme = dark)
            AlpineFab(onClick = {}, text = "Create", darkTheme = dark)
        }
    }
}
