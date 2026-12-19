package com.dolomitebyte.alpine.components.theme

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
    val buttonHeight: Dp = 48.dp,
    val fieldHeight: Dp = 56.dp,
    val chipHeight: Dp = 36.dp,
    val listRowMinHeight: Dp = 56.dp,
    val topBarHeight: Dp = 56.dp,
    val bottomNavHeight: Dp = 64.dp,
) {
    companion object {
        val Default: AlpineSpacing = AlpineSpacing()
    }
}

/** Concentric Alpine corner radii. Nested corners follow outer = inner + inset. */
@Immutable
data class AlpineRadii(
    val xs: Dp = 6.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val sheetTop: Dp = 24.dp,
    val dialog: Dp = 24.dp,
    val pill: Dp = 999.dp,
) {
    fun concentricOuter(inner: Dp, inset: Dp): Dp = inner + inset

    companion object {
        val Default: AlpineRadii = AlpineRadii()
    }
}

/** Unified Alpine motion durations. */
object AlpineMotion {
    const val FastMs: Int = 120
    const val StandardMs: Int = 200
    const val EmphasizedMs: Int = 280
    const val NavIndicatorMs: Int = 250
    const val ReducedMotionMs: Int = 120
    const val DialogFontScaleStack: Float = 1.3f
}
