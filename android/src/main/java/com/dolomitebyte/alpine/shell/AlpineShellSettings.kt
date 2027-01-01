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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Tune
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
        val extras = dedupeShellSettings(config.extraSettings)
        AlpineShellSettingsSection(stringResource(R.string.alpine_shell_general), darkTheme) {
            AlpineShellSettingsValueRow(Icons.Rounded.Palette, stringResource(R.string.alpine_shell_theme), config.themeLabel, darkTheme, config.onThemeClick)
            config.settingsGeneralLead?.let { lead ->
                AlpineShellSettingsDivider(darkTheme)
                lead()
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Language, stringResource(R.string.alpine_shell_language), config.languageLabel, darkTheme, config.onLanguageClick)
            config.settingsGeneralExtra?.let { general ->
                AlpineShellSettingsDivider(darkTheme)
                general()
            }
            extras.filter { it.sectionId() == AppShellSettingsSection.General }.forEach { item ->
                AlpineShellSettingsDivider(darkTheme)
                SettingsItemLine(item, darkTheme)
            }
        }
        config.settingsAppSections?.invoke()
        // Legacy settingsExtra used to append whole sections after Rechtliches. Keep it before legal
        // only when the app has not moved those rows into the section slots.
        if (config.settingsAppSections == null && config.settingsGeneralExtra == null && config.settingsGeneralLead == null) {
            extra?.invoke()
        }
        val dataItems = extras.filter { it.sectionId() == AppShellSettingsSection.Data }
        if (dataItems.isNotEmpty()) {
            AlpineShellSettingsSection(stringResource(R.string.alpine_shell_data), darkTheme) {
                dataItems.forEachIndexed { index, item ->
                    if (index > 0) AlpineShellSettingsDivider(darkTheme)
                    SettingsItemLine(item, darkTheme)
                }
            }
        }
        val helpItems = extras.filter { it.sectionId() == AppShellSettingsSection.Help }
        if (helpItems.isNotEmpty()) {
            AlpineShellSettingsSection(stringResource(R.string.alpine_shell_help), darkTheme) {
                helpItems.forEachIndexed { index, item ->
                    if (index > 0) AlpineShellSettingsDivider(darkTheme)
                    SettingsItemLine(item, darkTheme)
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
            config.settingsLegalExtra?.let { legal ->
                AlpineShellSettingsDivider(darkTheme)
                legal()
            }
            extras.filter { it.sectionId() == AppShellSettingsSection.Legal }.forEach { item ->
                AlpineShellSettingsDivider(darkTheme)
                SettingsItemLine(item, darkTheme)
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Info, stringResource(R.string.alpine_shell_imprint), "", darkTheme) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.imprintUrl))) }
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(Icons.Rounded.Email, stringResource(R.string.alpine_shell_feedback), "", darkTheme) {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${config.feedbackEmail}"))
                runCatching { context.startActivity(intent) }
            }
            config.settingsLegalTail?.let { tail ->
                AlpineShellSettingsDivider(darkTheme)
                tail()
            }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(
                Icons.Rounded.Apps,
                stringResource(R.string.alpine_shell_more_apps),
                "",
                darkTheme,
            ) { config.onOpenMoreApps?.invoke() }
            AlpineShellSettingsDivider(darkTheme)
            AlpineShellSettingsValueRow(
                Icons.Rounded.Code,
                stringResource(R.string.alpine_shell_licenses),
                "",
                darkTheme,
                config.onOpenLicenses,
            )
        }
        config.settingsDanger?.invoke()
        val dangerItems = extras.filter { it.sectionId() == AppShellSettingsSection.Danger }
        if (dangerItems.isNotEmpty()) {
            AlpineShellSettingsSection(stringResource(R.string.alpine_shell_danger), darkTheme) {
                dangerItems.forEachIndexed { index, item ->
                    if (index > 0) AlpineShellSettingsDivider(darkTheme)
                    SettingsItemLine(item, darkTheme)
                }
            }
        }
    }
}

@Composable
private fun SettingsItemLine(item: AppShellSettingsItem, darkTheme: Boolean) {
    val colors = alpineColors(darkTheme)
    AlpineShellSettingsRow(
        title = item.title,
        summary = item.summary,
        darkTheme = darkTheme,
        icon = item.icon ?: Icons.Rounded.Tune,
        iconTint = if (item.destructive) colors.error.fg else null,
        titleColor = if (item.destructive) colors.error.fg else null,
        onClick = item.onClick,
        summaryMaxLines = 1,
    )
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
