package com.dolomitebyte.alpine.shell

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.alpineColors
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
class AlpineAppShellScreenshotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun homeDark() = capture("shell_home_dark.png", dark = true)
    @Test fun homeLight() = capture("shell_home_light.png", dark = false)

    @Test
    fun settingsDark() {
        capture("shell_settings_dark.png", dark = true)
        compose.onNodeWithTag("open_drawer").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("alpine_shell_drawer").assertExists()
    }

    @Test
    fun emptyDark() = capture("shell_empty_dark.png", dark = true, empty = true)

    private fun capture(name: String, dark: Boolean, empty: Boolean = false) {
        compose.setContent { ShellSample(dark, empty) }
        compose.waitForIdle()
        val bitmap = compose.runOnUiThread {
            val view = compose.activity.window.decorView
            Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                view.draw(Canvas(it))
            }
        }
        val dir = File("/opt/cursor/artifacts/alpine-shell").apply { mkdirs() }
        File(dir, name).outputStream().use { out ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
        }
    }
}

@Composable
private fun ShellSample(dark: Boolean, empty: Boolean) {
    val scroll = rememberScrollState()
    AlpineAppShell(
        config = AppShellConfig(
            appName = "Pubdash",
            versionLabel = "v2.0.15-alpha",
            brandMark = {
                Box(Modifier.fillMaxSize().background(Color.White))
            },
            tabs = listOf(
                AppShellTab("home", "Übersicht", "Kennzahlen", Icons.Filled.Home),
                AppShellTab("modules", "Quellen", "Verbundene Dienste", Icons.Filled.Menu),
            ),
            account = AppShellAccount(signedIn = false),
            themeLabel = "System",
            languageLabel = "Deutsch",
            showBanner = true,
            bannerAdUnitId = null,
            privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
            imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
            feedbackEmail = "support@dolomitebyte.com",
        ),
        selectedTabId = "home",
        onTabSelected = {},
        darkTheme = dark,
    ) {
        val colors = alpineColors(dark)
        androidx.compose.runtime.CompositionLocalProvider(LocalAppShellScrollState provides scroll) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(colors.bg)
                    .verticalScroll(scroll)
                    .padding(20.dp),
            ) {
                Text(
                    if (empty) "Noch keine Einträge" else "Inhalt",
                    color = colors.textPrimary,
                )
            }
        }
    }
}
