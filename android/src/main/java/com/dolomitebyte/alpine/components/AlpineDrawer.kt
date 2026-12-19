package com.dolomitebyte.alpine.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/** Drawer header with app name and optional subtitle. */
@Composable
fun AlpineDrawerHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AlpineIconWell(size = AlpineIconWellSize.Large, tone = AlpineIconWellTone.Accent, darkTheme = darkTheme) {
            AlpineCheckIcon(it)
        }
        Spacer(Modifier.height(8.dp))
        AlpineText(title, AlpineTypography.Default.titleLarge, color = colors.textPrimary)
        if (!subtitle.isNullOrBlank()) {
            AlpineText(subtitle, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
        }
    }
}

data class AlpineDrawerUtilityItem(
    val label: String,
    val onClick: () -> Unit,
)

/** Utility rows such as settings and more apps. */
@Composable
fun AlpineDrawerUtilitySection(
    items: List<AlpineDrawerUtilityItem>,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    AlpineGroupedListCard(modifier = modifier.padding(horizontal = 16.dp), darkTheme = darkTheme) {
        items.forEachIndexed { index, item ->
            AlpineListRow(
                title = item.label,
                onClick = item.onClick,
                darkTheme = darkTheme,
                showDivider = index != items.lastIndex,
            )
        }
    }
}

/** Brand footer for the navigation drawer. */
@Composable
fun AlpineDrawerFooter(
    modifier: Modifier = Modifier,
    brand: String = "DolomiteByte",
    caption: String = "Alpine components",
    darkTheme: Boolean = isSystemInDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
    ) {
        AlpineDivider(darkTheme = darkTheme)
        Spacer(Modifier.height(12.dp))
        AlpineText(brand, AlpineTypography.Default.labelLarge, color = colors.textPrimary)
        AlpineText(caption, AlpineTypography.Default.caption, color = colors.textMuted)
    }
}
