package com.dolomitebyte.alpine.shell

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-w412dp-h640dp-xhdpi")
class AlpineShellHeaderTabScrollTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun switchingToAnUnscrolledTabExpandsTheHeaderAndReturningKeepsTheCollapsedTab() {
        var tab by mutableStateOf("settings")
        compose.setContent {
            AlpineAppShell(
                config = config(),
                selectedTabId = tab,
                onTabSelected = { tab = it },
                darkTheme = true,
            ) { tabId ->
                val scroll = LocalAppShellScrollState.current
                Column(
                    Modifier
                        .fillMaxSize()
                        .then(if (scroll != null) Modifier.verticalScroll(scroll) else Modifier),
                ) {
                    androidx.compose.material3.Text("Suche groß", color = androidx.compose.ui.graphics.Color.White)
                    Box(Modifier.height(1400.dp))
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Open Source Lizenzen").performScrollTo()
        compose.onNodeWithTag("alpine_shell_settings").performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.onNodeWithTag("alpine_shell_collapsed_title").assertIsDisplayed()
        save("header_tab_a_collapsed.png")

        compose.onAllNodesWithText("Suche").get(0).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Suche groß").assertIsDisplayed()
        compose.onNodeWithTag("alpine_shell_collapsed_title").assertDoesNotExist()
        save("header_tab_b_expanded.png")

        compose.onAllNodesWithText("Einstellungen").get(0).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("alpine_shell_collapsed_title").assertIsDisplayed()
    }

    private fun config() = AppShellConfig(
        appName = "Everscan",
        versionLabel = "v2",
        brandMark = {},
        tabs = listOf(
            AppShellTab("home", "Dokumente", "Scans", Icons.Filled.Home),
            AppShellTab("search", "Suche", "Finden", Icons.Filled.Menu),
            AppShellTab("settings", "Einstellungen", "Optionen", Icons.Filled.Settings),
        ),
        settingsTabId = "settings",
        account = AppShellAccount(signedIn = false),
        themeLabel = "System",
        languageLabel = "Deutsch",
        privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
        imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
        feedbackEmail = "support@dolomitebyte.com",
    )

    private fun save(name: String) {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val goldenFile = File("src/test/resources/shell-goldens/$name")
        if (!goldenFile.exists()) {
            goldenFile.parentFile?.mkdirs()
            goldenFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val golden = android.graphics.BitmapFactory.decodeFile(goldenFile.path)
        org.junit.Assert.assertTrue(golden != null && golden.sameAs(bitmap))
    }
}
