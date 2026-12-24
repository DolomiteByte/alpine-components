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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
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
    val subtitle: String? = null,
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
    val shadowAlpha = if (colors.dark) 0.55f else 0.22f
    Column(
        modifier = modifier
            .width(304.dp)
            .fillMaxHeight()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(0.dp),
                ambientColor = Color.Black.copy(alpha = shadowAlpha),
                spotColor = Color.Black.copy(alpha = shadowAlpha),
            )
            .background(colors.sheetSurface)
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = colors.hairline,
                    start = Offset(size.width - stroke / 2f, 0f),
                    end = Offset(size.width - stroke / 2f, size.height),
                    strokeWidth = stroke,
                )
            }
            .padding(vertical = 16.dp),
    ) {
        header()
        Spacer(Modifier.height(12.dp))
        items.forEach { item ->
            val selected = item.id == selectedId
            val twoLine = !item.subtitle.isNullOrBlank()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (twoLine) 58.dp else 52.dp)
                    .background(if (selected) colors.surfaceElevated else Color.Transparent)
                    .clickable(role = Role.Button) {
                        haptics.tick()
                        onItemSelected(item.id)
                    }
                    .padding(end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .width(3.dp)
                        .heightIn(min = if (twoLine) 58.dp else 52.dp)
                        .background(if (selected) colors.accent.primary else Color.Transparent),
                )
                Spacer(Modifier.width(17.dp))
                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    item.icon(if (selected) colors.accent.primary else colors.textSecondary)
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = if (twoLine) 8.dp else 6.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    AlpineText(
                        item.label,
                        AlpineTypography.Default.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (twoLine) {
                        AlpineText(
                            item.subtitle.orEmpty(),
                            AlpineTypography.Default.bodyMedium,
                            Modifier.padding(top = 2.dp),
                            colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!item.badge.isNullOrBlank()) {
                    AlpineStatusBadge(item.badge, darkTheme = darkTheme, size = AlpineBadgeSize.Sm)
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.weight(1f))
        footer()
    }
}
