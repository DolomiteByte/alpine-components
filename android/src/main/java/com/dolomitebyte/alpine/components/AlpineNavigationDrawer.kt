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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics

data class AlpineDrawerItem(
    val id: String,
    val label: String,
    val icon: @Composable (Color) -> Unit,
    val badge: String? = null,
    val subtitle: String? = null,
    val iconTint: Color? = null,
    val subtitleLeading: (@Composable () -> Unit)? = null,
)

/**
 * Shared side menu drawer metrics and colors.
 *
 * Host apps that wrap `ModalDrawerSheet` can use [Width] and [containerColor]
 * so every DolomiteByte app uses the same 304 dp sheet and canvas background.
 */
object AlpineDrawerDefaults {
    val Width = 304.dp

    @Composable
    fun containerColor(darkTheme: Boolean): Color = alpineColors(darkTheme).bg
}

/** L3 side menu drawer with a 304 dp canvas background and a full width active row. */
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
            .width(AlpineDrawerDefaults.Width)
            .fillMaxHeight()
            .background(AlpineDrawerDefaults.containerColor(darkTheme))
            .drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                drawRect(
                    color = colors.hairline,
                    topLeft = Offset(size.width - stroke, 0f),
                    size = Size(stroke, size.height),
                )
            },
    ) {
        header()
        Spacer(Modifier.height(8.dp))
        items.forEachIndexed { index, item ->
            AlpineDrawerItem(
                item = item,
                selected = item.id == selectedId,
                onClick = {
                    haptics.tick()
                    onItemSelected(item.id)
                },
                darkTheme = darkTheme,
            )
            if (index != items.lastIndex) {
                Spacer(Modifier.height(2.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Spacer(Modifier.weight(1f))
        footer()
    }
}

/**
 * Generic drawer row. Default has no fill. Active draws a 3 dp accent bar,
 * a 12 percent dark or 8 percent light fill, and an ink title.
 */
@Composable
fun AlpineDrawerItem(
    item: AlpineDrawerItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val twoLine = !item.subtitle.isNullOrBlank()
    val titleStyle = TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
    )
    val subtitleStyle = TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
    )
    val activeFill = Color(0xFF0054FF).copy(alpha = if (darkTheme) 0.12f else 0.08f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .background(if (selected) activeFill else Color.Transparent)
            .drawBehind {
                if (selected) {
                    drawRect(
                        color = Color(0xFF0054FF),
                        topLeft = Offset.Zero,
                        size = Size(3.dp.toPx(), size.height),
                    )
                }
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = if (selected) 13.dp else 16.dp, end = 16.dp)
            .then(Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Spacer(Modifier.width(3.dp))
        }
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            item.icon(
                item.iconTint
                    ?: if (selected) colors.accent.accentText else colors.textSecondary,
            )
        }
        Spacer(Modifier.width(13.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            AlpineText(
                item.label,
                titleStyle,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (twoLine) {
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item.subtitleLeading?.invoke()
                    AlpineText(
                        item.subtitle.orEmpty(),
                        subtitleStyle,
                        Modifier.weight(1f, fill = false),
                        colors.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (!item.badge.isNullOrBlank()) {
            AlpineStatusBadge(item.badge, darkTheme = darkTheme, size = AlpineBadgeSize.Sm)
        }
    }
}
