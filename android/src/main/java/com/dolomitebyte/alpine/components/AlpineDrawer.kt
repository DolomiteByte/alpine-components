package com.dolomitebyte.alpine.components

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineManrope
import com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme

/**
 * Standard side menu header: brand mark, title, and a 48 dp close button.
 * Apps supply a personalized [brandMark]. [subtitle] is ignored so existing
 * callers keep compiling while the header never draws a second line.
 */
@Composable
fun AlpineDrawerHeader(
    brandMark: @Composable () -> Unit,
    title: String,
    @Suppress("UNUSED_PARAMETER")
    subtitle: String? = null,
    onClose: () -> Unit,
    closeContentDescription: String = "Close",
    darkTheme: Boolean = alpineDarkTheme(),
    modifier: Modifier = Modifier,
) {
    val colors = alpineColors(darkTheme)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .padding(start = 16.dp, end = 12.dp)
                .testTag("alpine_drawer_header"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.padding(top = 18.dp, bottom = 16.dp)) {
                brandMark()
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(top = 18.dp, bottom = 16.dp),
            ) {
                AlpineText(
                    title,
                    TextStyle(
                        fontFamily = AlpineSpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        letterSpacing = (-0.3).sp,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("alpine_drawer_close"),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = closeContentDescription,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * AlpineDrawerAccountHeader Plan=SignedOut.
 *
 * Sits directly under the app row at the full 304 dp drawer width.
 * Top and bottom hairlines are 1 dp, Dark #24272C / Light #E6E8EB,
 * matching the Free and Pro account headers (border 1/0/1/0).
 */
@Composable
fun AlpineDrawerAccountHeader(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = alpineColors(darkTheme)
    val hairline = if (darkTheme) Color(0xFF24272C) else Color(0xFFE6E8EB)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .testTag("alpine_drawer_account_header"),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(hairline)
                .testTag("alpine_drawer_account_top_hairline"),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(hairline)
                .testTag("alpine_drawer_account_bottom_hairline"),
        )
    }
}

@Preview(name = "Drawer account signed out dark", showBackground = true, backgroundColor = 0xFF0B0C0E, widthDp = 304)
@Preview(name = "Drawer account signed out light", showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 304)
@Composable
private fun AlpineDrawerAccountHeaderPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.background(AlpineDrawerDefaults.containerColor(dark))) {
            AlpineDrawerHeader(
                brandMark = { AlpineDolomiteByteMark(size = 32.dp) },
                title = "Pubdash",
                onClose = {},
                darkTheme = dark,
            )
            AlpineDrawerAccountHeader(darkTheme = dark) {
                AlpineText(
                    "DolomiteByte Konto",
                    AlpineTypography.Default.titleMedium,
                    color = alpineColors(dark).textPrimary,
                )
                AlpineText(
                    "1 Konto für alle DolomiteByte Apps",
                    AlpineTypography.Default.bodyMedium,
                    color = alpineColors(dark).textSecondary,
                )
            }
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
 * Standard side menu footer: optional More apps row, then a round DolomiteByte
 * logo, brand label, and app version without a build number.
 *
 * Pass [onMoreAppsClick] to show the standardized More apps action. [moreAppsLabel]
 * overrides the localized default (`More apps` / `Weitere Apps`). The More apps
 * row is 48 dp with a 1 dp hairline above and below. The brand row is 56 dp.
 *
 * [promoContent] is deprecated. The Pro teaser belongs in the account header.
 */
@Composable
fun AlpineDrawerFooter(
    modifier: Modifier = Modifier,
    versionLabel: String = "v1.0.7",
    brand: String = "DolomiteByte",
    darkTheme: Boolean = alpineDarkTheme(),
    promoContent: (@Composable ColumnScope.() -> Unit)? = null,
    moreAppsLabel: String? = null,
    onMoreAppsClick: (() -> Unit)? = null,
) {
    val colors = alpineColors(darkTheme)
    val resolvedMoreAppsLabel = moreAppsLabel?.trim()?.takeIf { it.isNotEmpty() }
        ?: stringResource(R.string.alpine_drawer_more_apps)
    @Suppress("UNUSED_VARIABLE", "UNUSED_PARAMETER")
    val ignoredPromo = promoContent
    Column(modifier = modifier.fillMaxWidth()) {
        if (onMoreAppsClick != null) {
            AlpineDivider(darkTheme = darkTheme)
            AlpineDrawerMoreAppsRow(
                label = resolvedMoreAppsLabel,
                onClick = onMoreAppsClick,
                darkTheme = darkTheme,
            )
        }
        AlpineDivider(darkTheme = darkTheme)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp)
                .testTag("alpine_drawer_brand_row"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(
                    if (darkTheme) R.drawable.dolomitebyte_logo_on_dark
                    else R.drawable.dolomitebyte_logo_on_light,
                ),
                contentDescription = brand,
                modifier = Modifier.size(20.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.width(10.dp))
            AlpineText(
                brand,
                TextStyle(
                    fontFamily = AlpineManrope,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                Modifier.weight(1f),
                colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
            AlpineText(
                versionLabel,
                TextStyle(
                    fontFamily = AlpineManrope,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = colors.textMuted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AlpineDrawerMoreAppsRow(
    label: String,
    onClick: () -> Unit,
    darkTheme: Boolean,
) {
    val colors = alpineColors(darkTheme)
    val interactions = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(
                interactionSource = interactions,
                indication = ripple(color = colors.textPrimary),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp)
            .testTag("alpine_drawer_more_apps"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlpineAppsGridIcon(colors.textMuted)
        Spacer(Modifier.width(12.dp))
        AlpineText(
            label,
            TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 17.sp,
            ),
            Modifier.weight(1f),
            colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AlpineChevron(colors.textMuted, iconSize = 13.5.dp, strokeWidth = 1.5.dp)
    }
}

@Preview(name = "Drawer footer light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Preview(name = "Drawer footer dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF0B0C0E)
@Composable
private fun AlpineDrawerFooterPreview() {
    val dark = isSystemInDarkTheme()
    AlpineTheme(darkTheme = dark) {
        Column(Modifier.background(AlpineDrawerDefaults.containerColor(dark)).padding(vertical = 16.dp)) {
            AlpineDrawerFooter(
                versionLabel = "v1.0.7",
                darkTheme = dark,
                moreAppsLabel = if (dark) "More apps" else "Weitere Apps",
                onMoreAppsClick = {},
            )
        }
    }
}
