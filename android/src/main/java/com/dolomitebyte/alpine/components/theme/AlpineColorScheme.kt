package com.dolomitebyte.alpine.components.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Foreground, container, and hairline colors for one semantic status. */
@Immutable
data class AlpineStatusColors(
    val fg: Color,
    val bg: Color,
    val border: Color,
)

/** One step on the calm blue mood scale. Mood ratings never use red. */
@Immutable
data class AlpineMoodLevel(
    val level: Int,
    val container: Color,
    val content: Color,
)

/**
 * Semantic Alpine v2-alpha colors for one theme mode and one [AlpineAccentSlot].
 *
 * Neutral surfaces, borders, text, and status colors stay shared across apps.
 * Only [accent] changes with the selected app preset.
 */
@Immutable
data class AlpineColorScheme(
    val dark: Boolean,
    val accentSlot: AlpineAccentSlot,
    val canvas: Color,
    val canvasWeb: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val scrim: Color,
    val hairline: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textDisabled: Color,
    val textInverse: Color,
    val success: AlpineStatusColors,
    val warning: AlpineStatusColors,
    val error: AlpineStatusColors,
    val accent: AlpineAccentTokens,
    val moodScale: List<AlpineMoodLevel>,
    val sheetSurface: Color,
    val chartData: Color,
    val chartDataMuted: Color,
    val positive: Color,
    val negative: Color,
) {
    /** App canvas background. Dark `#0B0C0E`, light `#FFFFFF`. */
    val bg: Color get() = canvas
    /** DB Metrics `surface1`. */
    val surface1: Color get() = surface
    /** DB Metrics `surface2`. */
    val surface2: Color get() = if (dark) surfaceRaised else surfaceElevated
    /** DB Metrics `surface3`. */
    val surface3: Color get() = if (dark) surfaceElevated else surfaceSubtle
    /** DB Metrics `ink3`. */
    val ink3: Color get() = textMuted

    companion object {
        fun of(
            dark: Boolean,
            accent: AlpineAccentSlot = AlpineAccentSlot.DolomiteByte,
        ): AlpineColorScheme = if (dark) dark(accent) else light(accent)

        fun dark(accent: AlpineAccentSlot = AlpineAccentSlot.DolomiteByte): AlpineColorScheme =
            AlpineColorScheme(
                dark = true,
                accentSlot = accent,
                canvas = Color(0xFF0B0C0E),
                canvasWeb = Color(0xFF040608),
                surface = Color(0xFF121417),
                surfaceRaised = Color(0xFF181A1E),
                surfaceElevated = Color(0xFF202328),
                surfaceSubtle = Color(0xFF16181C),
                scrim = Color(0x8F000000),
                hairline = Color(0xFF24272C),
                borderStrong = Color(0xFF33373D),
                textPrimary = Color(0xFFF3F4F6),
                textSecondary = Color(0xFFA0A6AF),
                textMuted = Color(0xFF80868F),
                textDisabled = Color(0xFF4A4F56),
                textInverse = Color(0xFF0B0C0E),
                success = AlpineStatusColors(Color(0xFF2BD67B), Color(0xFF123528), Color(0xFF1F5B44)),
                warning = AlpineStatusColors(Color(0xFFF2B441), Color(0xFF33250B), Color(0xFF5C4315)),
                error = AlpineStatusColors(Color(0xFFFF4D5E), Color(0xFF3A171B), Color(0xFF6A2931)),
                accent = AlpineAccentPalette.tokens(accent, dark = true),
                moodScale = AlpineMoodScale.dark,
                sheetSurface = Color(0xFF16181C),
                chartData = Color(0xFF33D5EB),
                chartDataMuted = Color(0xFF2A5E68),
                positive = Color(0xFF2BD67B),
                negative = Color(0xFFFF6369),
            )

        fun light(accent: AlpineAccentSlot = AlpineAccentSlot.DolomiteByte): AlpineColorScheme =
            AlpineColorScheme(
                dark = false,
                accentSlot = accent,
                canvas = Color(0xFFFFFFFF),
                canvasWeb = Color(0xFFFFFFFF),
                surface = Color(0xFFF6F7F8),
                surfaceRaised = Color(0xFFFFFFFF),
                surfaceElevated = Color(0xFFEEF0F2),
                surfaceSubtle = Color(0xFFE4E7EA),
                scrim = Color(0x660B0C0E),
                hairline = Color(0xFFE6E8EB),
                borderStrong = Color(0xFFD2D6DB),
                textPrimary = Color(0xFF0B0C0E),
                textSecondary = Color(0xFF565C66),
                textMuted = Color(0xFF5F656E),
                textDisabled = Color(0xFFB4B9C0),
                textInverse = Color(0xFFF3F4F6),
                success = AlpineStatusColors(Color(0xFF077A3E), Color(0xFFE5F6EE), Color(0xFFB7E4CE)),
                warning = AlpineStatusColors(Color(0xFF855400), Color(0xFFFDF3DF), Color(0xFFF0D39A)),
                error = AlpineStatusColors(Color(0xFFE5323F), Color(0xFFF8E4E6), Color(0xFFEABCC0)),
                accent = AlpineAccentPalette.tokens(accent, dark = false),
                moodScale = AlpineMoodScale.light,
                sheetSurface = Color(0xFFFFFFFF),
                chartData = Color(0xFF0054FF),
                chartDataMuted = Color(0xFFB8CCFF),
                positive = Color(0xFF077A3E),
                negative = Color(0xFFC02533),
            )
    }
}

/** Calm blue ordinal mood scale from #93C5FD to #0054FF. Never use red for mood ratings. */
object AlpineMoodScale {
    val light: List<AlpineMoodLevel> = listOf(
        AlpineMoodLevel(1, Color(0xFF93C5FD), Color(0xFF0B0C0E)),
        AlpineMoodLevel(2, Color(0xFF60A5FA), Color(0xFF0B0C0E)),
        AlpineMoodLevel(3, Color(0xFF3B82F6), Color(0xFFFFFFFF)),
        AlpineMoodLevel(4, Color(0xFF1D4ED8), Color(0xFFFFFFFF)),
        AlpineMoodLevel(5, Color(0xFF0054FF), Color(0xFFFFFFFF)),
    )
    val dark: List<AlpineMoodLevel> = listOf(
        AlpineMoodLevel(1, Color(0xFF93C5FD), Color(0xFF0B0C0E)),
        AlpineMoodLevel(2, Color(0xFF60A5FA), Color(0xFF0B0C0E)),
        AlpineMoodLevel(3, Color(0xFF3B82F6), Color(0xFFFFFFFF)),
        AlpineMoodLevel(4, Color(0xFF1D4ED8), Color(0xFFFFFFFF)),
        AlpineMoodLevel(5, Color(0xFF0054FF), Color(0xFFFFFFFF)),
    )

    fun of(darkTheme: Boolean): List<AlpineMoodLevel> = if (darkTheme) dark else light

    fun level(dark: Boolean, level: Int): AlpineMoodLevel {
        val scale = of(dark)
        return scale[(level - 1).coerceIn(0, scale.lastIndex)]
    }
}
