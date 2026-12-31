package com.dolomitebyte.alpine.components.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Alpine 4 dp spacing grid and semantic layout sizes. */
@Immutable
data class AlpineSpacing(
    val space1: Dp = 4.dp,
    val space2: Dp = 8.dp,
    val space3: Dp = 12.dp,
    val space4: Dp = 16.dp,
    val space5: Dp = 20.dp,
    val space6: Dp = 24.dp,
    val space8: Dp = 32.dp,
    val space10: Dp = 40.dp,
    val space12: Dp = 48.dp,
    val hairline: Dp = 1.dp,
    val screenHorizontalCompact: Dp = 16.dp,
    val screenHorizontalStandard: Dp = 20.dp,
    val sectionGap: Dp = 24.dp,
    val sectionGapLarge: Dp = 32.dp,
    val cardPadding: Dp = 16.dp,
    val cardGap: Dp = 12.dp,
    val fieldPaddingHorizontal: Dp = 16.dp,
    val buttonPaddingHorizontal: Dp = 20.dp,
    val chipPaddingHorizontal: Dp = 12.dp,
    val minTouchTarget: Dp = 48.dp,
    val buttonHeight: Dp = 44.dp,
    val fieldHeight: Dp = 56.dp,
    val chipHeight: Dp = 36.dp,
    val listRowMinHeight: Dp = 60.dp,
    val topBarHeight: Dp = 56.dp,
    val bottomNavHeight: Dp = 64.dp,
) {
    companion object {
        val Default: AlpineSpacing = AlpineSpacing()
    }
}

/**
 * Alpine v2-alpha corner radii.
 * Regular tiles stay at 0 dp. Radii apply only to defined controls and L3 overlays.
 */
@Immutable
data class AlpineRadii(
    val tile: Dp = 0.dp,
    val xs: Dp = 6.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val sheetTop: Dp = 24.dp,
    val dialog: Dp = 16.dp,
    val toast: Dp = 12.dp,
    val emptyChart: Dp = 14.dp,
    val iconWell: Dp = 10.dp,
    val fab: Dp = 16.dp,
    val pill: Dp = 999.dp,
) {
    fun concentricOuter(inner: Dp, inset: Dp): Dp = inner + inset

    companion object {
        val Default: AlpineRadii = AlpineRadii()
    }
}

/** Unified Alpine v2-alpha motion durations, easings, and springs. */
object AlpineMotion {
    const val FastMs: Int = 120
    const val MicroMs: Int = 100
    const val QuickMs: Int = 180
    const val StandardMs: Int = 280
    const val EmphasizedMs: Int = 280
    const val NavIndicatorMs: Int = 250
    const val BottomTabsMs: Int = 250
    const val ButtonRadiusMs: Int = 220
    const val ButtonPressMs: Int = 100
    const val ButtonLoadingMs: Int = 900
    const val ButtonSuccessMs: Int = 200
    const val ButtonSuccessHoldMs: Int = 1400
    const val ListStaggerMs: Int = 40
    const val ListEnterMs: Int = 280
    const val ChartDrawMs: Int = 700
    const val ChartCrossfadeMs: Int = 180
    const val CountUpMs: Int = 900
    const val CountUpDelayMs: Int = 150
    const val ChartMorphMs: Int = 280
    const val SkeletonMs: Int = 1600
    const val SheetOpenMs: Int = 380
    const val SheetCloseMs: Int = 260
    const val ToastMs: Int = 280
    const val ToastHoldMs: Int = 3500
    const val ToastActionHoldMs: Int = 5000
    const val ReducedMotionMs: Int = 120
    const val DialogFontScaleStack: Float = 1.3f
    const val PressScale: Float = 0.97f

    val StandardEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    /** easeOutQuart, matching DB Metrics count-up. */
    val CountUpEasing: Easing = Easing { t ->
        val inverse = 1f - t
        1f - inverse * inverse * inverse * inverse
    }
    val DecelerateEasing: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val AccelerateEasing: Easing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)
    val ListEnterEasing: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val SegmentedEasing: Easing = CubicBezierEasing(0.25f, 0.9f, 0.3f, 1.0f)
}
