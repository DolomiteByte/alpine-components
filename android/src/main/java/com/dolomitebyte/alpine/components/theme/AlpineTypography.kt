package com.dolomitebyte.alpine.components.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.R

/** Bundled Space Grotesk Bold used for display and headlines. */
val AlpineSpaceGrotesk: FontFamily = FontFamily(
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
)

/** Bundled Manrope family used for UI, body, labels, and captions. */
val AlpineManrope: FontFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
)

private val Weight650 = FontWeight(650)

/** The nine Alpine v2-alpha text styles. */
@Immutable
data class AlpineTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val caption: TextStyle,
) {
    companion object {
        val Default: AlpineTypography = AlpineTypography(
            display = TextStyle(
                fontFamily = AlpineSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                lineHeight = 52.sp,
                letterSpacing = (-1.92).sp,
            ),
            headline = TextStyle(
                fontFamily = AlpineSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-1.12).sp,
            ),
            titleLarge = TextStyle(
                fontFamily = AlpineSpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.40).sp,
            ),
            titleMedium = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = Weight650,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.075).sp,
            ),
            bodyLarge = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
            ),
            labelLarge = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp,
            ),
            labelMedium = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = Weight650,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
            ),
            caption = TextStyle(
                fontFamily = AlpineManrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.10.sp,
            ),
        )
    }
}

/** Tabular figures for numbers, times, counters, and badges. */
fun TextStyle.withTabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")
