package com.dolomitebyte.alpine.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTheme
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
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class AlpineChartMotionScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun captureCountUpAndChartDrawFrames() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AlpineTheme {
                val colors = alpineColors(darkTheme = true)
                Column(
                    Modifier.fillMaxWidth().background(colors.canvas).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    AlpineKpiCard("Seitenaufrufe", "118.420", supportingText = "+18,4 %", darkTheme = true)
                    AlpineChart(
                        title = "Seitenaufrufe 30 Tage",
                        value = "118.420",
                        points = listOf(
                            AlpineChartPoint("16.11.", 40f),
                            AlpineChartPoint("24.11.", 62f),
                            AlpineChartPoint("01.12.", 55f),
                            AlpineChartPoint("08.12.", 78f),
                            AlpineChartPoint("15.12.", 90f),
                        ),
                        darkTheme = true,
                    )
                    MiniBarTrend(listOf(4200, 5100, 4800, 6300, 7100, 6900, 8400), darkTheme = true)
                    StepProgressRing(progress = 0.84f, label = "Ziel", darkTheme = true)
                }
            }
        }
        capture("db117-motion-000ms.png")
        composeRule.mainClock.advanceTimeBy(400)
        capture("db117-motion-400ms.png")
        composeRule.mainClock.advanceTimeBy(400)
        capture("db117-motion-800ms.png")
        composeRule.mainClock.advanceTimeBy(500)
        capture("db117-motion-1300ms.png")
    }

    private fun capture(name: String) {
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.waitForIdle()
        val bitmap = composeRule.runOnUiThread {
            val view = composeRule.activity.window.decorView
            Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                view.draw(Canvas(it))
            }
        }
        val dir = File(System.getProperty("alpine.screenshotDir") ?: "build/outputs/alpine-screenshots")
        dir.mkdirs()
        File(dir, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }
}
