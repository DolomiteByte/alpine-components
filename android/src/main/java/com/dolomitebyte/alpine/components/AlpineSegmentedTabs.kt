package com.dolomitebyte.alpine.components

import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/** One text-only destination in [AlpineSegmentedTabs]. */
data class AlpineSegmentedTabItem(
    val label: String,
    val enabled: Boolean = true,
    val icon: (@Composable (Color) -> Unit)? = null,
)

private val SegItemShape = RoundedCornerShape(8.dp)
private val SegTrackShape = RoundedCornerShape(10.dp)
private val SegItemStyle = androidx.compose.ui.text.TextStyle(
    fontFamily = AlpineManrope,
    fontWeight = FontWeight(650),
    fontSize = 13.sp,
    lineHeight = 18.sp,
)

/**
 * DB Metrics segmented control: 36 dp track, 10 dp radius, surface1 fill,
 * sliding 8 dp indicator, no outer border.
 */
@Composable
fun AlpineSegmentedTabs(
    items: List<AlpineSegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    containerColor: Color? = null,
    horizontalInset: Dp = 20.dp,
) {
    require(items.isNotEmpty()) { "AlpineSegmentedTabs needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    require(items.all { it.label.isNotBlank() }) { "Segmented tab labels must not be blank" }

    val colors = alpineColors(darkTheme)
    val track = containerColor ?: colors.surface1
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val pos by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = tween(
            if (reduced) 0 else 200,
            easing = AlpineMotion.SegmentedEasing,
        ),
        label = "seg",
    )

    BoxWithConstraints(
        modifier = modifier
            .padding(horizontal = horizontalInset)
            .fillMaxWidth()
            .height(36.dp)
            .clip(SegTrackShape)
            .background(track)
            .padding(3.dp)
            .selectableGroup(),
    ) {
        val segmentWidth = maxWidth / items.size
        Box(
            Modifier
                .offset(x = segmentWidth * pos)
                .width(segmentWidth)
                .fillMaxHeight()
                .then(
                    if (colors.dark) {
                        Modifier
                    } else {
                        Modifier.shadow(
                            2.dp,
                            SegItemShape,
                            ambientColor = Color(0x1F0B0C0E),
                            spotColor = Color(0x1F0B0C0E),
                        )
                    },
                )
                .clip(SegItemShape)
                .background(if (colors.dark) colors.surface3 else Color.White),
        )
        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint by animateColorAsState(
                    if (selected) colors.textPrimary else colors.textSecondary,
                    tween(90),
                    label = "segc",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(SegItemShape)
                        .alpha(if (item.enabled) 1f else 0.5f)
                        .semantics {
                            contentDescription = item.label
                            this.selected = selected
                            if (!item.enabled) disabled()
                        }
                        .clickable(
                            enabled = item.enabled,
                            role = Role.Tab,
                            onClick = {
                                if (index != selectedIndex) {
                                    haptics.tick()
                                    onTabSelected(index)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.icon != null) {
                            Box(Modifier.padding(end = 6.dp).height(16.dp).width(16.dp), contentAlignment = Alignment.Center) {
                                item.icon.invoke(tint)
                            }
                        }
                        AlpineText(
                            text = item.label,
                            style = SegItemStyle.copy(textAlign = TextAlign.Center),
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

/** DB Metrics name for [AlpineSegmentedTabs]. */
@Composable
fun AlpineSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) = AlpineSegmentedTabs(
    items = items.map(::AlpineSegmentedTabItem),
    selectedIndex = selectedIndex,
    onTabSelected = onSelected,
    modifier = modifier,
    darkTheme = darkTheme,
)

/** Editorial tab rail with a 2 x 24 dp accent indicator beside the selected tab. */
@Composable
fun AlpineTabRail(
    items: List<AlpineSegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    require(items.isNotEmpty()) { "AlpineTabRail needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val indicatorY by animateDpAsState(
        targetValue = 72.dp * selectedIndex + 24.dp,
        animationSpec = tween(
            if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.BottomTabsMs,
            easing = AlpineMotion.StandardEasing,
        ),
        label = "rail indicator",
    )
    Box(modifier = modifier.selectableGroup()) {
        Box(
            Modifier
                .offset(y = indicatorY)
                .width(2.dp)
                .height(24.dp)
                .background(colors.accent.primary),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint by animateColorAsState(
                    if (selected) colors.textPrimary else colors.textMuted,
                    tween(AlpineMotion.QuickMs),
                    label = "rail tint",
                )
                Row(
                    modifier = Modifier
                        .height(72.dp)
                        .selectable(selected = selected, enabled = item.enabled, role = Role.Tab) {
                            onTabSelected(index)
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.width(2.dp))
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (item.icon != null) {
                            Box(Modifier.height(24.dp).width(24.dp), contentAlignment = Alignment.Center) {
                                item.icon.invoke(tint)
                            }
                        }
                        AlpineText(
                            item.label,
                            AlpineTypography.Default.nav,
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

@Preview(name = "Segmented light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Segmented dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineSegmentedTabsPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineSegmentedTabs(
            items = listOf("Week", "Month", "Year").map(::AlpineSegmentedTabItem),
            selectedIndex = 0,
            onTabSelected = {},
            darkTheme = dark,
            modifier = Modifier.padding(24.dp),
        )
    }
}
