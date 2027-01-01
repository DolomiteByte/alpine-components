package com.dolomitebyte.alpine.shell

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.AlpineLargeTitleBlock
import com.dolomitebyte.alpine.components.AlpineText
import com.dolomitebyte.alpine.components.R
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors

@Composable
fun AlpineShellSettings(
    config: AppShellConfig,
    darkTheme: Boolean,
    scrollState: androidx.compose.foundation.ScrollState,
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
        AlpineLargeTitleBlock(
            title = stringResource(R.string.alpine_shell_settings),
            darkTheme = darkTheme,
        )
        SettingsSection(stringResource(R.string.alpine_shell_account_section), darkTheme) {
            SettingsLine(
                title = config.account.displayName ?: stringResource(R.string.alpine_shell_account),
                summary = when {
                    !config.account.signedIn -> stringResource(R.string.alpine_shell_signed_out)
                    config.account.proActive -> stringResource(R.string.alpine_shell_pro_active)
                    else -> stringResource(R.string.alpine_shell_signed_in)
                },
                darkTheme = darkTheme,
                onClick = config.onAccount,
            )
            SettingsLine(
                title = stringResource(R.string.alpine_shell_cloud_backup),
                summary = stringResource(
                    if (config.account.cloudBackupActive) R.string.alpine_shell_cloud_pro
                    else R.string.alpine_shell_cloud_free,
                ),
                darkTheme = darkTheme,
                onClick = config.onCloudBackup,
            )
            SettingsLine(
                title = stringResource(
                    if (config.account.proActive) R.string.alpine_shell_manage_plan
                    else R.string.alpine_shell_discover_pro,
                ),
                summary = config.account.planSummary.ifBlank {
                    stringResource(if (config.account.proActive) R.string.alpine_shell_pro_active else R.string.alpine_shell_plan_free)
                },
                darkTheme = darkTheme,
                onClick = config.onDiscoverPro,
            )
        }
        SettingsSection(stringResource(R.string.alpine_shell_general), darkTheme) {
            SettingsLine(stringResource(R.string.alpine_shell_theme), config.themeLabel, darkTheme, config.onThemeClick)
            SettingsLine(stringResource(R.string.alpine_shell_language), config.languageLabel, darkTheme, config.onLanguageClick)
            config.extraSettings.filter { it.section == "general" }.forEach { item ->
                SettingsLine(item.title, item.summary, darkTheme, item.onClick)
            }
        }
        if (!config.account.cloudBackupActive) {
            SettingsSection(stringResource(R.string.alpine_shell_backup_section), darkTheme) {
                SettingsLine(
                    title = stringResource(R.string.alpine_shell_backup),
                    summary = stringResource(R.string.alpine_shell_backup_summary),
                    darkTheme = darkTheme,
                    onClick = config.onManualBackup,
                )
            }
        }
        val extraSections = config.extraSettings.filter { it.section != "general" }.groupBy { it.section }
        extraSections.forEach { (section, items) ->
            SettingsSection(section, darkTheme) {
                items.forEach { item -> SettingsLine(item.title, item.summary, darkTheme, item.onClick) }
            }
        }
        SettingsSection(stringResource(R.string.alpine_shell_legal), darkTheme) {
            SettingsLine(
                title = stringResource(R.string.alpine_shell_feedback),
                summary = config.feedbackEmail,
                darkTheme = darkTheme,
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${config.feedbackEmail}"))
                    runCatching { context.startActivity(intent) }
                },
            )
            SettingsLine(
                title = stringResource(R.string.alpine_shell_privacy),
                summary = "",
                darkTheme = darkTheme,
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.privacyUrl))) }
                },
            )
            SettingsLine(
                title = stringResource(R.string.alpine_shell_imprint),
                summary = "",
                darkTheme = darkTheme,
                onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(config.imprintUrl))) }
                },
            )
            SettingsLine(
                title = stringResource(R.string.alpine_shell_version),
                summary = config.versionLabel,
                darkTheme = darkTheme,
                onClick = {},
            )
        }
    }
}

@Composable
private fun SettingsSection(title: String, darkTheme: Boolean, content: @Composable () -> Unit) {
    val colors = alpineColors(darkTheme)
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        AlpineText(
            text = title,
            style = AlpineTypography.Default.labelLarge,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        content()
    }
}

@Composable
private fun SettingsLine(title: String, summary: String, darkTheme: Boolean, onClick: () -> Unit) {
    val colors = alpineColors(darkTheme)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            AlpineText(title, AlpineTypography.Default.titleMedium, color = colors.textPrimary)
            if (summary.isNotBlank()) {
                AlpineText(summary, AlpineTypography.Default.bodyMedium, color = colors.textSecondary)
            }
        }
    }
}
