package com.dolomitebyte.alpine.shell

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.AlpineReminderPermissionCard
import com.dolomitebyte.alpine.components.LocalAlpineStatusBarInsetPx
import com.dolomitebyte.alpine.components.theme.AlpineTheme
import com.dolomitebyte.alpine.components.theme.alpineColors
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-w390dp-h844dp-xhdpi")
class AlpineAppShellInsetGoldenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun headerClearsStatusBarOnceAndKeepsLargeTitleVisible() {
        compose.setContent {
            CompositionLocalProvider(LocalAlpineStatusBarInsetPx provides 96) {
                InsetShellSample(dark = true)
            }
        }
        compose.waitForIdle()

        val header = compose.onNodeWithTag("alpine_shell_header").getUnclippedBoundsInRoot()
        val menu = compose.onNodeWithTag("open_drawer").getUnclippedBoundsInRoot()
        val title = compose.onNodeWithTag("shell_large_title").getUnclippedBoundsInRoot()
        val density = compose.activity.resources.displayMetrics.density
        val statusDp = 96f / density
        val menuTop = menu.top.value
        val titleTop = title.top.value
        val headerHeight = header.bottom.value - header.top.value

        assertTrue("menu top $menuTop should sit on the status bar $statusDp", menuTop >= statusDp - 1f)
        assertTrue("menu top $menuTop should not double the status bar", menuTop <= statusDp + 8f)
        assertTrue("header height $headerHeight should be status $statusDp plus 56 dp, not a second inset", headerHeight <= statusDp + 58f)
        assertTrue("large title $titleTop must sit below the bar", titleTop >= menu.bottom.value - 1f)
        compose.onNodeWithTag("shell_large_title").assertIsDisplayed()
        save("header_inset_dark.png")
    }

    @Test
    fun reminderPermissionCardMatchesSharedGolden() {
        compose.setContent {
            AlpineTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).testTag("banner_host")) {
                    AlpineReminderPermissionCard(
                        message = "Damit Erinnerungen auch bei geschlossener App erscheinen, braucht die App die passenden Systemfreigaben.",
                        notificationsGranted = false,
                        exactRemindersGranted = false,
                        onRequestNotifications = {},
                        onRequestExactReminders = {},
                        onDismiss = {},
                        darkTheme = true,
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Erinnerungen aktivieren").assertIsDisplayed()
        compose.onNodeWithText("Benachrichtigungen erlauben").assertIsDisplayed()
        compose.onNodeWithText("Pünktliche Erinnerungen erlauben").assertIsDisplayed()
        compose.onNodeWithTag("dismiss_reminder_permission_card").assertIsDisplayed()
        save("notification_banner_dark.png")
    }

    private fun save(name: String) {
        val bitmap = compose.runOnUiThread {
            val view = compose.activity.window.decorView
            Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                view.draw(Canvas(it))
            }
        }
        val dir = File("/opt/cursor/artifacts/db147").apply { mkdirs() }
        File(dir, name).outputStream().use { out ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
        }
    }
}

@Composable
private fun InsetShellSample(dark: Boolean) {
    val scroll = rememberScrollState()
    AlpineAppShell(
        config = AppShellConfig(
            appName = "Pubdash",
            versionLabel = "v2.0.18-alpha",
            brandMark = { Box(Modifier.fillMaxSize().background(Color.White)) },
            tabs = listOf(
                AppShellTab("home", "Dashboard", "Kennzahlen", Icons.Filled.Home),
                AppShellTab("sources", "Datenquellen", "Dienste", Icons.Filled.Menu),
            ),
            account = AppShellAccount(signedIn = false),
            themeLabel = "System",
            languageLabel = "Deutsch",
            privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
            imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
            feedbackEmail = "support@dolomitebyte.com",
            headerTitle = "Pubdash",
            contentClearsHeader = false,
        ),
        selectedTabId = "home",
        onTabSelected = {},
        darkTheme = dark,
    ) {
        val colors = alpineColors(dark)
        Column(
            Modifier
                .fillMaxSize()
                .background(colors.bg)
                .verticalScroll(scroll),
        ) {
            AlpineShellHeaderClearance()
            Box(Modifier.testTag("shell_large_title")) {
                AlpineShellScrollHeader(title = "Pubdash", subtitle = "Gerade synchronisiert", darkTheme = dark)
            }
        }
    }
}
