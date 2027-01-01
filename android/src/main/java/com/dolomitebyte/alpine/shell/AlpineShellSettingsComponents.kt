package com.dolomitebyte.alpine.shell

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.AlpineSectionHeader
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

/** Pubdash settings section header plus its rows. */
@Composable
fun AlpineShellSettingsSection(
    title: String,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    border: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        AlpineSectionHeader(title = title, darkTheme = darkTheme, border = border)
        content()
    }
}

/** Hairline between settings rows, inset to the text column. */
@Composable
fun AlpineShellSettingsDivider(darkTheme: Boolean) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 64.dp)
            .height(1.dp)
            .background(alpineColors(darkTheme).hairline),
    )
}

/** Pubdash settings row: 32 dp icon slot, title, optional summary, trailing chevron. */
@Composable
fun AlpineShellSettingsRow(
    title: String,
    summary: String,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    iconTint: Color? = null,
    titleColor: Color? = null,
    leading: (@Composable () -> Unit)? = null,
    summaryMaxLines: Int = Int.MAX_VALUE,
) {
    val colors = alpineColors(darkTheme)
    val clickable = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .then(clickable)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            if (leading != null) {
                leading()
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint ?: colors.textSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = AlpineTypography.Default.titleMedium, color = titleColor ?: colors.textPrimary)
            if (summary.isNotBlank()) {
                Text(
                    summary,
                    style = if (summaryMaxLines == 1) AlpineTypography.Default.caption else AlpineTypography.Default.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = summaryMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
            )
        }
    }
}

/** Settings row with the current value on the right, matching Pubdash Design and Sprache. */
@Composable
fun AlpineShellSettingsValueRow(
    icon: ImageVector,
    title: String,
    value: String,
    darkTheme: Boolean,
    onClick: () -> Unit,
) {
    val colors = alpineColors(darkTheme)
    AlpineShellSettingsRow(
        icon = icon,
        title = title,
        summary = "",
        darkTheme = darkTheme,
        onClick = onClick,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotBlank()) {
                    Text(value, style = AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
                }
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            }
        },
    )
}
