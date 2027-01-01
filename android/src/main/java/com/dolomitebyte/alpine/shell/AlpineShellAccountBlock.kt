package com.dolomitebyte.alpine.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.AlpineDrawerAccountHeader
import com.dolomitebyte.alpine.components.AlpineText
import com.dolomitebyte.alpine.components.R
import com.dolomitebyte.alpine.components.theme.AlpineTypography

/** Pubdash signed-out account block: logo tile, subtitle, sign-in button, Pro card. */
@Composable
fun AlpineShellAccountBlock(
    account: AppShellAccount,
    darkTheme: Boolean,
    onSignIn: () -> Unit,
    onDiscoverPro: () -> Unit,
) {
    val ink = if (darkTheme) Color(0xFFF3F4F6) else Color(0xFF0B0C0E)
    val subtitle = if (darkTheme) Color(0xFF9CA3AF) else Color(0xFF5A606A)
    val accentText = if (darkTheme) Color(0xFF5C93FF) else Color(0xFF0047D9)
    val badgeFill = if (darkTheme) Color(0xFF181A1E) else Color(0xFFEEF0F2)
    val badgeBorder = if (darkTheme) Color(0xFF33373D) else Color(0xFFD2D6DB)
    val titleStyle = AlpineTypography.Default.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
    val subtitleStyle = AlpineTypography.Default.bodyMedium.copy(fontWeight = FontWeight.Medium, fontSize = 11.5.sp, lineHeight = 16.sp)
    val ctaStyle = AlpineTypography.Default.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, lineHeight = 18.sp)
    val pillStyle = AlpineTypography.Default.labelMedium.copy(
        fontFamily = AlpineTypography.Default.titleMedium.fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.4.sp,
    )
    AlpineDrawerAccountHeader(darkTheme = darkTheme, modifier = Modifier.testTag("account_drawer_block")) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClick = onSignIn)
                .testTag("account_drawer_identity"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(1.dp, badgeBorder, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeFill)
                    .testTag("account_drawer_brand"),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(
                        if (darkTheme) R.drawable.dolomitebyte_logo_on_dark else R.drawable.dolomitebyte_logo_on_light,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                AlpineText(
                    text = if (account.signedIn) account.displayName ?: account.email.orEmpty() else stringResource(R.string.alpine_shell_account),
                    style = titleStyle,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                AlpineText(
                    text = if (account.signedIn) account.email.orEmpty() else stringResource(R.string.alpine_shell_account_subtitle),
                    style = subtitleStyle,
                    color = subtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!account.signedIn) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0054FF))
                    .clickable(role = Role.Button, onClick = onSignIn)
                    .testTag("account_drawer_sign_in"),
                contentAlignment = Alignment.Center,
            ) {
                AlpineText(stringResource(R.string.alpine_shell_sign_in), titleStyle, color = Color.White, maxLines = 1)
            }
        }
        if (!account.proActive) {
            val fill = if (darkTheme) Color(0xFF181A1E) else Color(0xFFEEF0F2)
            val border = if (darkTheme) Color(0xFF33373D) else Color(0xFFD2D6DB)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .border(1.dp, border, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(fill)
                    .clickable(role = Role.Button, onClick = onDiscoverPro)
                    .padding(12.dp)
                    .testTag("account_drawer_pro_cta"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF0054FF))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    AlpineText("PRO", pillStyle, color = Color.White, maxLines = 1)
                }
                AlpineText(
                    stringResource(R.string.alpine_shell_discover_pro_drawer),
                    ctaStyle,
                    Modifier.weight(1f),
                    color = ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    painter = painterResource(R.drawable.ic_shell_arrow),
                    contentDescription = null,
                    tint = accentText,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
