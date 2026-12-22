package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/** One text-only destination in [AlpineSegmentedTabs]. */
data class AlpineSegmentedTabItem(
    val label: String,
    val enabled: Boolean = true,
    val icon: (@Composable (Color) -> Unit)? = null,
)

/**
 * Compact segmented control. The selected thumb slides over 200 ms.
 */
@Composable
fun AlpineSegmentedTabs(
    items: List<AlpineSegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    containerColor: Color? = null,
) {
    require(items.isNotEmpty()) { "AlpineSegmentedTabs needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    require(items.all { it.label.isNotBlank() }) { "Segmented tab labels must not be blank" }

    val colors = alpineColors(darkTheme)
    val track = containerColor ?: colors.surfaceElevated
    var trackWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val segmentWidth = if (items.isNotEmpty() && trackWidth > 0) {
        with(density) { ((trackWidth / items.size).toDp()) }
    } else {
        0.dp
    }
    val thumbOffset by animateDpAsState(
        targetValue = segmentWidth * selectedIndex,
        animationSpec = tween(AlpineMotion.StandardMs, easing = AlpineMotion.SegmentedEasing),
        label = "segment thumb",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(track)
            .padding(4.dp)
            .onSizeChanged { trackWidth = it.width }
            .selectableGroup(),
    ) {
        if (segmentWidth > 0.dp) {
            Box(
                Modifier
                    .offset(x = thumbOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (colors.dark) colors.surfaceRaised else Color.White),
            )
        }
        Row(Modifier.fillMaxWidth().fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint by animateColorAsState(
                    if (selected) colors.textPrimary else colors.textSecondary,
                    tween(90),
                    label = "segment tint",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .alpha(if (item.enabled) 1f else 0.5f)
                        .semantics { contentDescription = item.label }
                        .selectable(
                            selected = selected,
                            enabled = item.enabled,
                            role = Role.Tab,
                            indication = ripple(color = colors.accent.accentText),
                            interactionSource = null,
                            onClick = { onTabSelected(index) },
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
                            style = AlpineTypography.Default.labelMedium.copy(textAlign = TextAlign.Center),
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

/** Editorial tab rail with a 2 x 24 dp accent indicator beside the selected tab. */
@Composable
fun AlpineTabRail(
    items: List<AlpineSegmentedTabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    require(items.isNotEmpty()) { "AlpineTabRail needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val indicatorY by animateDpAsState(
        targetValue = 72.dp * selectedIndex + 24.dp,
        animationSpec = tween(
            if (reduced) AlpineMotion.ReducedMotionMs else AlpineMotion.BottomTabsMs,
            easing = AlpineMotion.DecelerateEasing,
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
                if (selected) colors.accent.primary else colors.textMuted,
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
                        AlpineTypography.Default.caption,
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
