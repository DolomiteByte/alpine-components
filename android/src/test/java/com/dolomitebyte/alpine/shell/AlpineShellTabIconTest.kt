package com.dolomitebyte.alpine.shell

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "de-w412dp-h915dp-xhdpi")
class AlpineShellTabIconTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun filledTabIconUsesThePubdashSizeAndWeight() {
        compose.setContent {
            Box(Modifier.size(24.dp).background(Color.Black)) {
                AlpineShellFilledTabIcon(Icons.Rounded.WbSunny, Color.White)
            }
        }
        compose.waitForIdle()
        val bitmap = compose.runOnUiThread {
            val view = compose.activity.window.decorView
            Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also {
                view.draw(Canvas(it))
            }
        }
        var ink = 0
        var minX = bitmap.width
        var maxX = -1
        var minY = bitmap.height
        var maxY = -1
        val iconPx = 48
        for (y in 0 until iconPx) {
            for (x in 0 until iconPx) {
                if ((bitmap.getPixel(x, y) and 0xFF) > 40) {
                    ink++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        val width = maxX - minX + 1
        val height = maxY - minY + 1
        assertTrue("filled icon width $width", width in 36..52)
        assertTrue("filled icon height $height", height in 36..52)
        assertTrue("filled icon ink $ink", ink >= 280)
    }
}
