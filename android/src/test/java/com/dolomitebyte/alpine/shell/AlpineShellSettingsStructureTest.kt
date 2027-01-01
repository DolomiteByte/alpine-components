package com.dolomitebyte.alpine.shell

import androidx.activity.ComponentActivity
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "de-w412dp-h915dp")
class AlpineShellSettingsStructureTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun settingsKeepsOneSectionAndDropsDuplicateIds() {
        val items = listOf(
            AppShellSettingsItem("notifications", "Allgemein", "Benachrichtigungen", icon = Icons.Rounded.Notifications) {},
            AppShellSettingsItem("notifications", "general", "Benachrichtigungen", icon = Icons.Rounded.Notifications) {},
            AppShellSettingsItem("backup", "Daten", "Sichern & Wiederherstellen") {},
            AppShellSettingsItem("faq", "Hilfe", "FAQ", icon = Icons.Rounded.Help) {},
            AppShellSettingsItem("delete", "danger", "Daten löschen", icon = Icons.Rounded.Delete, destructive = true) {},
        )
        assertEquals(listOf("notifications", "faq", "delete"), dedupeShellSettings(items).map { it.id })
        compose.setContent {
            AlpineShellSettings(
                config = AppShellConfig(
                    appName = "Test",
                    versionLabel = "v1",
                    brandMark = {},
                    tabs = emptyList(),
                    account = AppShellAccount(signedIn = false),
                    themeLabel = "Systemstandard",
                    languageLabel = "Deutsch",
                    extraSettings = items,
                    privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
                    imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
                    feedbackEmail = "support@dolomitebyte.com",
                ),
                darkTheme = true,
                scrollState = rememberScrollState(),
            )
        }
        compose.onAllNodesWithText("Allgemein").assertCountEquals(1)
        compose.onAllNodesWithText("Rechtliches").assertCountEquals(1)
        compose.onAllNodesWithText("Benachrichtigungen").assertCountEquals(1)
        compose.onAllNodesWithText("Sichern & Wiederherstellen").assertCountEquals(1)
        compose.onAllNodesWithText("Support").assertCountEquals(1)
        compose.onAllNodesWithText("Datenschutzerklärung").assertCountEquals(1)
        compose.onAllNodesWithText("Impressum").assertCountEquals(1)
        compose.onNodeWithText("FAQ").assertExists()
        compose.onNodeWithText("Daten löschen").assertExists()
        compose.onNodeWithText("Weitere Apps").assertExists()
        compose.onNodeWithText("Open Source Lizenzen").assertExists()
    }

    @Test
    fun settingsAlwaysIncludeMoreAppsAndLicenses() {
        compose.setContent {
            AlpineShellSettings(
                config = AppShellConfig(
                    appName = "Test",
                    versionLabel = "v1",
                    brandMark = {},
                    tabs = emptyList(),
                    account = AppShellAccount(signedIn = false),
                    themeLabel = "Systemstandard",
                    languageLabel = "Deutsch",
                    privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
                    imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
                    feedbackEmail = "support@dolomitebyte.com",
                ),
                darkTheme = false,
                scrollState = rememberScrollState(),
            )
        }
        compose.onAllNodesWithText("Weitere Apps").assertCountEquals(1)
        compose.onAllNodesWithText("Open Source Lizenzen").assertCountEquals(1)
    }
}
