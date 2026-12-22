package com.dolomitebyte.alpine.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

/**
 * Borderless period pills matching DB Metrics. The active pill uses surface2,
 * never the cobalt accent fill.
 */
@Composable
fun AlpinePeriodPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    require(items.isNotEmpty()) { "AlpinePeriodPicker needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val pillFill = if (colors.dark) colors.surfaceRaised else colors.surfaceElevated
    val motionMs = if (reduced) 0 else 200
    val colorMs = if (reduced) 0 else 90

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .selectableGroup(),
    ) {
        val itemWidth = maxWidth / items.size
        val pillOffset by animateDpAsState(
            targetValue = itemWidth * selectedIndex,
            animationSpec = tween(motionMs, easing = AlpineMotion.SegmentedEasing),
            label = "period pill",
        )
        Box(
            Modifier
                .offset(x = pillOffset)
                .width(itemWidth)
                .fillMaxHeight()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(pillFill),
        )
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            items.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val tint by animateColorAsState(
                    targetValue = if (selected) colors.textPrimary else colors.textSecondary,
                    animationSpec = tween(colorMs),
                    label = "period tint",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .defaultMinSize(minHeight = 48.dp)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = {
                                haptics.tick()
                                onSelected(index)
                            },
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AlpineText(label, AlpineTypography.Default.labelMedium, color = tint, maxLines = 1)
                }
            }
        }
    }
    }
}
