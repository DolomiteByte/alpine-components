package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics

data class AlpineDrawerItem(
    val id: String,
    val label: String,
    val icon: @Composable (Color) -> Unit,
    val badge: String? = null,
)

/** L3 side menu drawer with a 304 dp sheet surface and active accent bar. */
@Composable
fun AlpineNavigationDrawer(
    items: List<AlpineDrawerItem>,
    selectedId: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    header: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val haptics = rememberAlpineHaptics()
    Column(
        modifier = modifier
            .width(304.dp)
            .fillMaxHeight()
            .alpineL3Surface(colors, RoundedCornerShape(0.dp), fill = colors.sheetSurface)
            .padding(vertical = 12.dp),
    ) {
        header()
        items.forEach { item ->
            val selected = item.id == selectedId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(if (selected) colors.surfaceElevated else Color.Transparent)
                    .clickable(role = Role.Button) {
                        haptics.tick()
                        onItemSelected(item.id)
                    }
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .heightIn(min = 48.dp)
                        .background(if (selected) colors.accent.primary else Color.Transparent),
                )
                Spacer(Modifier.width(13.dp))
                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    item.icon(if (selected) colors.accent.primary else colors.textSecondary)
                }
                Spacer(Modifier.width(12.dp))
                AlpineText(
                    item.label,
                    AlpineTypography.Default.titleMedium,
                    Modifier.weight(1f),
                    colors.textPrimary,
                )
                if (!item.badge.isNullOrBlank()) {
                    AlpineStatusBadge(item.badge, darkTheme = darkTheme, size = AlpineBadgeSize.Sm)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        footer()
    }
}
