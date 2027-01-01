package com.dolomitebyte.alpine.shell

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.R
import com.dolomitebyte.alpine.components.theme.alpineColors

@Composable
fun AlpineShellSettings(
    config: AppShellConfig,
    darkTheme: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
    extra: (@Composable () -> Unit)? = config.settingsExtra,
    clearHeader: Boolean = false,
) {
    val colors = alpineColors(darkTheme)
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(scrollState)
            .testTag("alpine_shell_settings"),
    ) {
        if (clearHeader) {
            androidx.compose.foundation.layout.Spacer(
                Modifier
                    .statusBarsPadding()
                    .height(56.dp),
            )
        }
        AlpineShellScrollHeader(stringResource(R.string.alpine_shell_settings), darkTheme = darkTheme)
        AlpineShellSettingsSection(stringResource(R.string.alpine_shell_account_section), darkTheme, border = false) {
            SettingsLine(
                title = config.account.displayName ?: stringResource(R.string.alpine_shell_account),
                summary = when {
                    !config.account.signedIn -> stringResource(R.string.alpine_shell_signed_out)
                    config.account.proActive -> stringResource(R.string.alpine_shell_pro_active)
                    else -> stringResource(R.string.alpine_shell_signed_in)
                },
                darkTheme = darkTheme,
                onClick = config.onAccount,
                leading = {
                    androidx.compose.foundation.Image(
                        painter = painterResource(
                            if (darkTheme) R.drawable.dolomitebyte_logo_on_dark else R.drawable.dolomitebyte_logo_on_light,
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    )
                },
            )
            AlpineShellSettingsDivider(darkTheme)
            SettingsLine(
                icon = Icons.Outlined.Cloud,
                title = stringResource(R.string.alpine_shell_cloud_backup),
                summary = stringResource(
                    if (config.account.cloudBackupActive) R.string.alpine_shell_cloud_pro
                    else R.string.alpine_shell_cloud_free,
                ),
                darkTheme = darkTheme,
                onClick = config.onCloudBackup,
            )
            AlpineShellSettingsDivider(darkTheme)
            SettingsLine(
                title = stringResource(
                    if (config.account.proActive) R.string.alpine_shell_manage_plan
                    else R.string.alpine_shell_discover_pro,
                ),
                summary = config.account.planSummary.ifBlank { stringResource(R.string.alpine_shell_plan_free) },
                darkTheme = darkTheme,
                onClick = config.onDiscoverPro,
                leading = {
                    Icon(
                        painter = painterResource(R.drawable.ic_shell_star_outline),
                        contentDescription = null,
                        tint = Color(0xFF0A64FF),
                        modifier = Modifier.size(22.dp),
                    )
                },
            )
        }
        AlpineShellSettingsSection(stringResource(R.string.alpine_shell_general), darkTheme) {
            AlpineShellSettingsValueRow(Icons.Rounded.Palette, stringResource(R.string.alpine_shell_theme), config.themeLabel, darkTheme, config.onThemeClick)
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Language, stringResource(R.string.alpine_shell_language), config.languageLabel, darkTheme, config.onLanguageClick)
            config.extraSettings.filter { it.section == "general" }.forEach { item ->
                AlpineShellSettingsDivider(darkTheme)
                SettingsLine(Icons.Rounded.Info, item.title, item.summary, darkTheme, item.onClick)
            }
        }
        val extraSections = config.extraSettings.filter { it.section != "general" }.groupBy { it.section }
        extraSections.forEach { (section, items) ->
            AlpineShellSettingsSection(section, darkTheme) {
                items.forEachIndexed { index, item ->
                    if (index > 0) AlpineShellSettingsDivider(darkTheme)
                    SettingsLine(Icons.Rounded.Info, item.title, item.summary, darkTheme, item.onClick)
                }
            }
        }
        AlpineShellSettingsSection(stringResource(R.string.alpine_shell_legal), darkTheme) {
            AlpineShellSettingsValueRow(
                Icons.Rounded.PrivacyTip,
                stringResource(R.string.alpine_shell_privacy),
                "",
                darkTheme,
            ) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.privacyUrl))) }
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Email, stringResource(R.string.alpine_shell_feedback), "", darkTheme) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${config.feedbackEmail}"))
                runCatching { context.startActivity(intent) }
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Info, stringResource(R.string.alpine_shell_imprint), "", darkTheme) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.imprintUrl))) }
            }
        }
        extra?.invoke()
    }
}

@Composable
private fun SettingsLine(
    icon: ImageVector? = null,
    title: String,
    summary: String,
    darkTheme: Boolean,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    AlpineShellSettingsRow(
        title = title,
        summary = summary,
        darkTheme = darkTheme,
        icon = icon,
        onClick = onClick,
        leading = leading,
        summaryMaxLines = 1,
    )
}
