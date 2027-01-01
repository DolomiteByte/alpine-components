package com.dolomitebyte.alpine.shell

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import com.dolomitebyte.alpine.components.alpineStatusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Content screens read this scroll state so the shell header can collapse. */
val LocalAppShellScrollState = staticCompositionLocalOf<ScrollState?> { null }

/** Clears the overlay app bar once: status bar plus the 56 dp bar. */
@Composable
fun AlpineShellHeaderClearance(modifier: Modifier = Modifier) {
    Spacer(
        modifier
            .fillMaxWidth()
            .alpineStatusBarsPadding()
            .height(56.dp),
    )
}

/** Large title that scrolls away under the shell app bar, matching Pubdash. */
@Composable
fun AlpineShellScrollHeader(title: String, subtitle: String? = null, darkTheme: Boolean) {
    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth()) {
        com.dolomitebyte.alpine.components.AlpineLargeTitleBlock(
            title = title,
            subtitle = subtitle,
            darkTheme = darkTheme,
        )
    }
}

/**
 * Tab destination. The shell draws [filledIcon] at 24 dp on the tab bar.
 * [icon] is the drawer glyph and may stay an outline icon.
 */
data class AppShellTab(
    val id: String,
    val label: String,
    val drawerSubtitle: String = "",
    val filledIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val icon: @Composable (Color) -> Unit = { tint -> AlpineShellFilledTabIcon(filledIcon, tint) },
)

/** Filled tab icon at the Pubdash size. The tab bar always uses this renderer. */
@Composable
fun AlpineShellFilledTabIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color) {
    androidx.compose.material3.Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(24.dp),
    )
}

data class AppShellMenuItem(
    val id: String,
    val label: String,
    val subtitle: String = "",
    val icon: @Composable (Color) -> Unit,
    val onClick: () -> Unit,
)

/** Standard settings sections. App rows are sorted into these by id, never appended as a second copy. */
enum class AppShellSettingsSection {
    General,
    Data,
    Help,
    Legal,
    Danger,
}

data class AppShellSettingsItem(
    val id: String,
    val section: String,
    val title: String,
    val summary: String = "",
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

internal fun AppShellSettingsItem.sectionId(): AppShellSettingsSection = when (section.trim().lowercase()) {
    "general", "allgemein" -> AppShellSettingsSection.General
    "data", "daten" -> AppShellSettingsSection.Data
    "help", "hilfe" -> AppShellSettingsSection.Help
    "legal", "rechtliches" -> AppShellSettingsSection.Legal
    "danger", "gefahr" -> AppShellSettingsSection.Danger
    else -> AppShellSettingsSection.Data
}

/** Drops reserved shell ids and later duplicates. First id wins. */
fun dedupeShellSettings(items: List<AppShellSettingsItem>): List<AppShellSettingsItem> {
    val reserved = setOf("account", "backup", "theme", "language", "privacy", "support", "imprint")
    val seen = mutableSetOf<String>()
    return items.filter { item -> item.id !in reserved && seen.add(item.id) }
}

data class AppShellAccount(
    val signedIn: Boolean,
    val displayName: String? = null,
    val email: String? = null,
    val initials: String? = null,
    val proActive: Boolean = false,
    val cloudBackupActive: Boolean = false,
    val planSummary: String = "",
)

/**
 * Everything an app supplies to [AlpineAppShell]. Chrome, settings, backup entry,
 * more apps, account, and the banner stay inside the shell.
 */
data class AppShellConfig(
    val appName: String,
    val versionLabel: String,
    val brandMark: @Composable () -> Unit,
    val tabs: List<AppShellTab>,
    val account: AppShellAccount,
    val themeLabel: String,
    val languageLabel: String,
    val extraMenuItems: List<AppShellMenuItem> = emptyList(),
    val extraSettings: List<AppShellSettingsItem> = emptyList(),
    val showBanner: Boolean = false,
    val bannerAdUnitId: String? = null,
    val privacyUrl: String,
    val imprintUrl: String,
    val feedbackEmail: String,
    val onThemeClick: () -> Unit = {},
    val onLanguageClick: () -> Unit = {},
    val onAccount: () -> Unit = {},
    val onDiscoverPro: () -> Unit = {},
    val onCloudBackup: () -> Unit = {},
    val onManualBackup: () -> Unit = {},
    val moreApps: @Composable (onBack: () -> Unit) -> Unit = {},
    /** Opens the same catalog as the drawer entry Weitere Apps. */
    val onOpenMoreApps: (() -> Unit)? = null,
    /** Opens the app's open-source license notices. */
    val onOpenLicenses: () -> Unit = {},
    val accountScreen: @Composable (onClose: () -> Unit) -> Unit = {},
    val proScreen: @Composable (onClose: () -> Unit) -> Unit = {},
    val backupScreen: @Composable (onClose: () -> Unit) -> Unit = {},
    val drawerItems: List<AppShellMenuItem>? = null,
    val settingsTabId: String? = null,
    val settingsContent: (@Composable () -> Unit)? = null,
    val settingsExtra: (@Composable () -> Unit)? = null,
    /** Rows that belong in Allgemein, after Design and before Sprache. */
    val settingsGeneralLead: (@Composable () -> Unit)? = null,
    /** Rows that belong in Allgemein, after Sprache. */
    val settingsGeneralExtra: (@Composable () -> Unit)? = null,
    /** App sections such as Daten, Einheiten or Scan. Rendered before Hilfe and Rechtliches. */
    val settingsAppSections: (@Composable () -> Unit)? = null,
    /** Extra legal rows such as AGB. Privacy, Support and Impressum stay shell rows. */
    val settingsLegalExtra: (@Composable () -> Unit)? = null,
    /** Weitere Apps, Lizenzen and similar rows after Support. */
    val settingsLegalTail: (@Composable () -> Unit)? = null,
    /** Destructive rows at the very bottom. */
    val settingsDanger: (@Composable () -> Unit)? = null,
    val accountHeader: (@Composable () -> Unit)? = null,
    val headerActions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    val collapseProgress: Float? = null,
    val banner: (@Composable () -> Unit)? = null,
    val headerTitle: String? = null,
    val contentClearsHeader: Boolean = true,
    val selectedDrawerId: String? = null,
    val settingsRequest: Int = 0,
)
