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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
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

/** L3 side menu drawer with a 304 dp canvas background and active accent bar. */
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
    val titleStyle = TextStyle(
        fontFamily = AlpineManrope,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val subtitleStyle = TextStyle(
        fontFamily = AlpineManrope,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    Column(
        modifier = modifier
            .width(AlpineDrawerDefaults.Width)
            .fillMaxHeight()
            .background(AlpineDrawerDefaults.containerColor(darkTheme))
            .drawBehind {
                val stroke = 1.dp.toPx()
                drawLine(
                    color = colors.hairline,
                    start = Offset(size.width - stroke / 2f, 0f),
                    end = Offset(size.width - stroke / 2f, size.height),
                    strokeWidth = stroke,
                )
            },
    ) {
        header()
        Spacer(Modifier.height(12.dp))
        items.forEach { item ->
            val selected = item.id == selectedId
            val twoLine = !item.subtitle.isNullOrBlank()
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.surface2 else Color.Transparent)
                    .drawBehind {
                        if (selected) {
                            val barWidth = 3.dp.toPx()
                            val barHeight = 28.dp.toPx()
                            drawRoundRect(
                                color = Color(0xFF0054FF),
                                topLeft = Offset(0f, (size.height - barHeight) / 2f),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(1.5.dp.toPx()),
                            )
                        }
                    }
                    .clickable(role = Role.Button) {
                        haptics.tick()
                        onItemSelected(item.id)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    item.icon(
                        item.iconTint
                            ?: if (selected) Color(0xFF0054FF) else colors.textSecondary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    AlpineText(
                        item.label,
                        titleStyle.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        maxLines = 2,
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
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.weight(1f))
        footer()
    }
}
