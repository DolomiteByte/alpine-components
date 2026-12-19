package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/** One text-only destination in [AlpineSegmentedTabs]. */
data class AlpineSegmentedTabItem(
    val label: String,
    val enabled: Boolean = true,
)

/**
 * Compact segmented control. The track uses surfaceElevated, 12 dp radius, and
 * 4 dp inset. The selected segment uses surfaceRaised and 8 dp radius.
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(track)
            .padding(4.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) colors.surfaceRaised else Color.Transparent)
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
                AlpineText(
                    text = item.label,
                    style = AlpineTypography.Default.labelMedium.copy(textAlign = TextAlign.Center),
                    color = if (selected) colors.textPrimary else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Editorial tab rail with a 2 dp accent indicator under the selected tab. */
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
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            ColumnTab(
                label = item.label,
                selected = selected,
                enabled = item.enabled,
                indicator = colors.accent.focus,
                text = if (selected) colors.textPrimary else colors.textSecondary,
                onClick = { onTabSelected(index) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ColumnTab(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    indicator: Color,
    text: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier
            .height(48.dp)
            .selectable(selected = selected, enabled = enabled, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            AlpineText(
                label,
                AlpineTypography.Default.labelMedium,
                color = text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) indicator else Color.Transparent),
        )
    }
}

@Preview(name = "Segmented light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Segmented dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineSegmentedTabsPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        AlpineSegmentedTabs(
            items = listOf("7 T", "30 T", "3 M", "6 M").map(::AlpineSegmentedTabItem),
            selectedIndex = 2,
            onTabSelected = {},
            darkTheme = dark,
            modifier = Modifier.padding(24.dp),
        )
    }
}
