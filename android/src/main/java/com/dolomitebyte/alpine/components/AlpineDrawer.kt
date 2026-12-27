package com.dolomitebyte.alpine.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * Pubdash-standard side menu header: brand mark, title, optional subtitle, and a
 * 40 dp close button. Apps supply a personalized [brandMark].
 */
@Composable
fun AlpineDrawerHeader(
    brandMark: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClose: () -> Unit,
    closeContentDescription: String = "Close",
    darkTheme: Boolean = alpineDarkTheme(),
    modifier: Modifier = Modifier,
) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        brandMark()
        Column(Modifier.weight(1f)) {
            AlpineText(
                title,
                AlpineTypography.Default.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                AlpineText(
                    subtitle,
                    AlpineTypography.Default.bodyMedium,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = closeContentDescription,
                tint = colors.textMuted,
            )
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
    darkTheme: Boolean = alpineDarkTheme(),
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

/**
 * Standard side menu footer: optional promo slot, then a DolomiteByte mark,
 * brand label, and app version.
 */
@Composable
fun AlpineDrawerFooter(
    modifier: Modifier = Modifier,
    versionLabel: String = "v2.0.0-alpha",
    brand: String = "DolomiteByte",
    darkTheme: Boolean = alpineDarkTheme(),
    promoContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    Column(modifier = modifier.fillMaxWidth()) {
        AlpineDivider(darkTheme = darkTheme)
        if (promoContent != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                content = promoContent,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlpineDolomiteByteMark(
                size = 20.dp,
                tint = colors.textMuted,
                darkTheme = darkTheme,
            )
            Spacer(Modifier.width(8.dp))
            AlpineText(
                brand,
                AlpineTypography.Default.caption,
                Modifier.weight(1f),
                colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AlpineText(
                versionLabel,
                AlpineTypography.Default.caption,
                color = colors.textMuted,
                maxLines = 1,
            )
        }
    }
}
