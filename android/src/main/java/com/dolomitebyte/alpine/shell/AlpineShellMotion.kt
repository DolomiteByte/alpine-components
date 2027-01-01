package com.dolomitebyte.alpine.shell

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.dolomitebyte.alpine.components.theme.AlpineMotion

/** Screen, tab, list, chart, and press motion copied from the Pubdash shell. */
object AlpineShellMotion {
    const val TabEnterMs: Int = 200
    const val TabEnterDelayMs: Int = 100
    const val TabExitMs: Int = 150
    const val TabSlideDp: Int = 30
    const val ListEnterMs: Int = AlpineMotion.ListEnterMs
    const val ListStaggerMs: Int = AlpineMotion.ListStaggerMs
    const val ChartDrawMs: Int = AlpineMotion.ChartDrawMs
    const val PressScale: Float = AlpineMotion.PressScale
    val Decelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Accelerate = CubicBezierEasing(0.3f, 0f, 1f, 1f)
}

@Composable
fun rememberAlpineShellReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
}
