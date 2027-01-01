package com.dolomitebyte.alpine.shell

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import java.io.File
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-w412dp-h915dp-xhdpi")
class AlpineAppShellGoldenTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun homeDarkMatchesGolden() {
        compose.setContent {
            AlpineAppShell(
                config = goldenConfig(),
                selectedTabId = "home",
                onTabSelected = {},
                darkTheme = true,
            ) {
                Box(Modifier.fillMaxSize())
            }
        }
        compose.waitForIdle()
        val actual = capture()
        val goldenFile = File("src/test/resources/shell-goldens/home_dark.png")
        if (!goldenFile.exists()) {
            goldenFile.parentFile?.mkdirs()
            goldenFile.outputStream().use { actual.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val golden = BitmapFactory.decodeFile(goldenFile.path)
        assertTrue("golden size ${golden.width}x${golden.height} vs ${actual.width}x${actual.height}", golden.width == actual.width && golden.height == actual.height)
        var diff = 0
        val chromeBottom = (actual.height * 0.18f).toInt()
        val tabTop = (actual.height * 0.88f).toInt()
        for (y in 0 until actual.height) {
            if (y > chromeBottom && y < tabTop) continue
            for (x in 0 until actual.width) {
                if (actual.getPixel(x, y) != golden.getPixel(x, y)) diff++
            }
        }
        val allowed = 40
        assertTrue("chrome pixels differ: $diff allowed $allowed", diff <= allowed)
    }

    private fun goldenConfig() = AppShellConfig(
        appName = "Pubdash",
        versionLabel = "v2.0.15-alpha",
        brandMark = {},
        tabs = listOf(
            AppShellTab("home", "Übersicht", "Kennzahlen", Icons.Filled.Home),
            AppShellTab("sources", "Quellen", "Dienste", Icons.Filled.Menu),
        ),
        account = AppShellAccount(signedIn = false),
        themeLabel = "System",
        languageLabel = "Deutsch",
        privacyUrl = "https://dolomitebyte.com/de/legal/privacy",
        imprintUrl = "https://dolomitebyte.com/de/legal/imprint",
        feedbackEmail = "support@dolomitebyte.com",
    )

    private fun capture(): Bitmap = compose.runOnUiThread {
        val view = compose.activity.window.decorView
        Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
            view.draw(Canvas(it))
        }
    }
}
