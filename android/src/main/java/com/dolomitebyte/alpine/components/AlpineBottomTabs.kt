package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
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
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/** One destination in [AlpineBottomTabs]. The label describes its decorative icon. */
data class AlpineBottomTabItem(
    val label: String,
    val icon: @Composable (Color) -> Unit,
    val enabled: Boolean = true,
)

/**
 * Alpine bottom navigation. The selected tab uses a primaryContainer pill with
 * accent text. The bar applies the navigation bar inset by default.
 */
@Composable
fun AlpineBottomTabs(
    items: List<AlpineBottomTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    containerColor: Color? = null,
) {
    require(items.isNotEmpty()) { "AlpineBottomTabs needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }

    val colors = alpineColors(darkTheme)
    val surface = containerColor ?: colors.surface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surface)
            .windowInsetsPadding(windowInsets),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.hairline))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .selectableGroup()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = when {
                    !item.enabled -> colors.textDisabled
                    selected -> colors.accent.accentText
                    else -> colors.textMuted
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) colors.accent.primaryContainer else Color.Transparent)
                        .alpha(if (item.enabled) 1f else 0.5f)
                        .semantics { contentDescription = item.label }
                        .selectable(
                            selected = selected,
                            enabled = item.enabled,
                            role = Role.Tab,
                            indication = ripple(color = colors.accent.accentText),
                            interactionSource = null,
                            onClick = { onTabSelected(index) },
                        )
                        .padding(horizontal = 8.dp)
                        .animateContentSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { item.icon(tint) }
                    if (selected) {
                        AlpineText(
                            text = item.label,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .weight(1f, fill = false),
                            style = AlpineTypography.Default.labelMedium,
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

@Preview(name = "Bottom tabs light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Bottom tabs dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineBottomTabsPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineBottomTabs(
            items = listOf(
                AlpineBottomTabItem("Start", icon = { AlpinePlusIcon(it) }),
                AlpineBottomTabItem("Suche", icon = { AlpineSearchIcon(it) }),
                AlpineBottomTabItem("Profil", icon = { AlpineCheckIcon(it) }),
            ),
            selectedIndex = 0,
            onTabSelected = {},
            darkTheme = dark,
        )
    }
}
