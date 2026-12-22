package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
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
)

/**
 * Alpine bottom navigation. The selected tab shows a 24 x 2 dp top indicator.
 * Icon and label stay visible. Selection animates over 220 ms.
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
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }

    val colors = alpineColors(darkTheme)
    val surface = containerColor ?: colors.canvas
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surface)
            .windowInsetsPadding(windowInsets),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
        BoxWithConstraints(Modifier.fillMaxWidth().height(64.dp)) {
            val tabWidth = maxWidth / items.size
            val indicatorX by animateDpAsState(
                targetValue = tabWidth * selectedIndex + (tabWidth - 24.dp) / 2,
                animationSpec = tween(
                    if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.BottomTabsMs,
                    easing = AlpineMotion.DecelerateEasing,
                ),
                label = "tab indicator",
            )
            Box(
                Modifier
                    .offset(x = indicatorX)
                    .width(24.dp)
                    .height(2.dp)
                    .background(colors.accent.primary),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val tint by animateColorAsState(
                        targetValue = when {
                            !item.enabled -> colors.textDisabled
                            selected -> colors.accent.primary
                            else -> colors.textMuted
                        },
                        animationSpec = tween(AlpineMotion.QuickMs),
                        label = "tab tint",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .alpha(if (item.enabled) 1f else 0.5f)
                            .semantics { contentDescription = item.label }
                            .selectable(
                                selected = selected,
                                enabled = item.enabled,
                                role = Role.Tab,
                                indication = ripple(color = colors.accent.accentText),
                                interactionSource = null,
                                onClick = {
                                    haptics.tick()
                                    onTabSelected(index)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(2.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                    item.icon(tint)
                                    AlpineNotificationDot(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 3.dp, y = (-2).dp),
                                        darkTheme = darkTheme,
                                        visible = item.badge,
                                    )
                                }
                                AlpineText(
                                    text = item.label,
                                    style = AlpineTypography.Default.nav,
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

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
