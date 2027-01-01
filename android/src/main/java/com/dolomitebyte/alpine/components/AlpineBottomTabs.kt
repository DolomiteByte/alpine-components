package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/** One destination in [AlpineBottomTabs]. The label describes its decorative icon. */
data class AlpineBottomTabItem(
    val label: String,
    val icon: @Composable (Color) -> Unit,
    val enabled: Boolean = true,
    val badge: Boolean = false,
    val selectedIcon: (@Composable (Color) -> Unit)? = null,
)

/**
 * DB Metrics bottom navigation: canvas background, 64 dp content plus gesture
 * inset, ink active labels, and a sliding 24 x 2 dp accent indicator.
 */
@Composable
fun AlpineBottomTabs(
    items: List<AlpineBottomTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    containerColor: Color? = null,
) {
    require(items.isNotEmpty()) { "AlpineBottomTabs needs at least one item" }
    require(selectedIndex == -1 || selectedIndex in items.indices) { "selectedIndex must refer to an item" }

    val colors = alpineColors(darkTheme)
    val surface = containerColor ?: colors.canvas
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val density = LocalDensity.current
    val bottomInset = with(density) { windowInsets.getBottom(density).toDp() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(surface)
            .drawBehind {
                drawRect(colors.hairline, Offset.Zero, Size(size.width, 1.dp.toPx()))
            }
            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Horizontal)),
    ) {
        val itemW = maxWidth / items.size
        val indicatorX by animateDpAsState(
            targetValue = itemW * selectedIndex.coerceAtLeast(0) + (itemW - 24.dp) / 2,
            animationSpec = tween(
                if (reduced) AlpineMotion.ReducedMotionMs else 250,
                easing = AlpineMotion.StandardEasing,
            ),
            label = "navInd",
        )
        Box(Modifier.fillMaxWidth().height(64.dp + bottomInset)) {
            Row(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .height(64.dp)
                    .fillMaxWidth()
                    .selectableGroup(),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val tint by animateColorAsState(
                        targetValue = when {
                            !item.enabled -> colors.textDisabled
                            selected -> colors.textPrimary
                            else -> colors.textMuted
                        },
                        animationSpec = tween(AlpineMotion.QuickMs),
                        label = "navc",
                    )
                    Box(
                        Modifier
                            .width(itemW)
                            .fillMaxHeight()
                            .alpha(if (item.enabled) 1f else 0.5f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = false, radius = 36.dp),
                                enabled = item.enabled,
                                role = Role.Tab,
                                onClick = {
                                    haptics.tick()
                                    onTabSelected(index)
                                },
                            )
                            .semantics {
                                this.selected = selected
                                contentDescription = item.label
                            },
                    ) {
                        Column(
                            Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                val painter = if (selected) item.selectedIcon ?: item.icon else item.icon
                                painter(tint)
                                if (item.badge) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp)
                                            .size(11.dp)
                                            .clip(CircleShape)
                                            .background(surface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(colors.error.fg),
                                        )
                                    }
                                }
                            }
                            val fontScale = LocalDensity.current.fontScale
                            val nav = AlpineTypography.Default.nav
                            val navStyle = if (fontScale > 1.15f) {
                                nav.copy(
                                    fontSize = nav.fontSize * (1.15f / fontScale),
                                    lineHeight = nav.lineHeight * (1.15f / fontScale),
                                )
                            } else {
                                nav
                            }
                            AlpineText(
                                text = item.label,
                                style = navStyle,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            if (selectedIndex >= 0) {
                Box(
                    Modifier
                        .offset(x = indicatorX)
                        .size(24.dp, 2.dp)
                        .clip(RoundedCornerShape(bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(colors.accent.primary),
                )
            }
        }
    }
}

/** DB Metrics name for [AlpineBottomTabs]. */
@Composable
fun AlpineBottomNav(
    items: List<AlpineBottomTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    containerColor: Color? = null,
) = AlpineBottomTabs(items, selectedIndex, onTabSelected, modifier, darkTheme, windowInsets, containerColor)

/** Alias used by host apps that call the bar a navigation bar. */
@Composable
fun AlpineNavigationBar(
    items: List<AlpineBottomTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    containerColor: Color? = null,
) = AlpineBottomTabs(items, selectedIndex, onTabSelected, modifier, darkTheme, windowInsets, containerColor)

@Preview(name = "Bottom tabs light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Bottom tabs dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineBottomTabsPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineBottomTabs(
            items = listOf(
                AlpineBottomTabItem("Home", icon = { AlpinePlusIcon(it) }),
                AlpineBottomTabItem("Journal", icon = { AlpineSearchIcon(it) }),
                AlpineBottomTabItem("Profile", icon = { AlpineCheckIcon(it) }),
            ),
            selectedIndex = 0,
            onTabSelected = {},
            darkTheme = dark,
        )
    }
}
