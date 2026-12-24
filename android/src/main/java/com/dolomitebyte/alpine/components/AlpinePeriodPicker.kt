package com.dolomitebyte.alpine.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineMotion
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.rememberAlpineHaptics
import com.dolomitebyte.alpine.components.theme.rememberAlpineReducedMotion

private val PeriodItemStyle = androidx.compose.ui.text.TextStyle(
    fontFamily = AlpineManrope,
    fontWeight = FontWeight(650),
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontFeatureSettings = "tnum",
)

/**
 * DB Metrics period picker: 40 dp bar, 16 dp inset, content-sized 32 dp pills
 * on surface2, never a cobalt fill.
 */
@Composable
fun AlpinePeriodPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    hint: String? = null,
) {
    require(items.isNotEmpty()) { "AlpinePeriodPicker needs at least one item" }
    require(selectedIndex in items.indices) { "selectedIndex must refer to an item" }
    val colors = alpineColors(darkTheme)
    val reduced = rememberAlpineReducedMotion()
    val haptics = rememberAlpineHaptics()
    val density = LocalDensity.current
    val positions = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val selected = positions[selectedIndex]
    val motionMs = if (reduced) 0 else 200
    val colorMs = if (reduced) 0 else 90
    val pillX by animateDpAsState(
        targetValue = with(density) { (selected?.first ?: 0f).toDp() },
        animationSpec = tween(motionMs, easing = AlpineMotion.SegmentedEasing),
        label = "ppx",
    )
    val pillW by animateDpAsState(
        targetValue = with(density) { (selected?.second ?: 0f).toDp() },
        animationSpec = tween(motionMs, easing = AlpineMotion.SegmentedEasing),
        label = "ppw",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 16.dp)
            .selectableGroup(),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (selected != null) {
            Box(
                Modifier
                    .offset(x = pillX)
                    .width(pillW)
                    .height(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface2),
            )
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val tint by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
                    animationSpec = tween(colorMs),
                    label = "ppc",
                )
                Box(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .onGloballyPositioned {
                            positions[index] = it.positionInParent().x to it.size.width.toFloat()
                        }
                        .clickable(role = Role.Tab) {
                            if (index != selectedIndex) {
                                haptics.tick()
                                onSelected(index)
                            }
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AlpineText(label, PeriodItemStyle, color = tint, maxLines = 1)
                }
            }
            Spacer(Modifier.weight(1f))
            if (!hint.isNullOrBlank()) {
                AlpineText(
                    hint,
                    androidx.compose.ui.text.TextStyle(
                        fontFamily = AlpineManrope,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                    ),
                    color = colors.textMuted,
                    maxLines = 1,
                )
            }
        }
    }
}
