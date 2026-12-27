package com.dolomitebyte.alpine.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dolomitebyte.alpine.components.theme.AlpineAccentPalette
import com.dolomitebyte.alpine.components.theme.AlpineAccentSlot
import com.dolomitebyte.alpine.components.theme.AlpineColorScheme
import com.dolomitebyte.alpine.components.theme.AlpineMoodScale
import com.dolomitebyte.alpine.components.theme.AlpineRadii
import com.dolomitebyte.alpine.components.theme.AlpineSpacing
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlpineTokensTest {
    @Test
    fun darkAndLightNeutralTokensMatchAlpineV2() {
        val dark = AlpineColorScheme.dark()
        val light = AlpineColorScheme.light()
        assertEquals(Color(0xFF0B0C0E), dark.canvas)
        assertEquals(Color(0xFF0B0C0E), dark.bg)
        assertEquals(Color(0xFF121417), dark.surface)
        assertEquals(Color(0xFF181A1E), dark.surfaceRaised)
        assertEquals(Color(0xFF202328), dark.surfaceElevated)
        assertEquals(Color(0xFF16181C), dark.surfaceSubtle)
        assertEquals(Color(0xFF24272C), dark.hairline)
        assertEquals(Color(0xFF33373D), dark.borderStrong)
        assertEquals(Color(0xFFF3F4F6), dark.textPrimary)
        assertEquals(Color(0xFFA0A6AF), dark.textSecondary)
        assertEquals(Color(0xFF80868F), dark.textMuted)
        assertEquals(Color(0xFF565C66), light.textSecondary)
        assertEquals(Color(0xFF5F656E), light.textMuted)
        assertEquals(Color(0xFF4A4F56), dark.textDisabled)
        assertEquals(Color(0xFFFFFFFF), light.canvas)
        assertEquals(Color(0xFFFFFFFF), light.bg)
        assertEquals(Color(0xFFF6F7F8), light.surface)
        assertEquals(Color(0xFFFFFFFF), light.surfaceRaised)
        assertEquals(Color(0xFFEEF0F2), light.surfaceElevated)
        assertEquals(Color(0xFFE4E7EA), light.surfaceSubtle)
        assertEquals(Color(0xFFE6E8EB), light.hairline)
        assertEquals(Color(0xFFD2D6DB), light.borderStrong)
        assertEquals(Color(0xFF0B0C0E), light.textPrimary)
        assertEquals(Color(0xFF33D5EB), dark.chartData)
        assertEquals(Color(0xFF2A5E68), dark.chartDataMuted)
        assertEquals(Color(0xFF0054FF), light.chartData)
        assertEquals(Color(0xFFB8CCFF), light.chartDataMuted)
    }

    @Test
    fun statusTokensMatchAlpineV2() {
        val dark = AlpineColorScheme.dark()
        val light = AlpineColorScheme.light()
        assertEquals(Color(0xFF2BD67B), dark.success.fg)
        assertEquals(Color(0xFF123528), dark.success.bg)
        assertEquals(Color(0xFFF2B441), dark.warning.fg)
        assertEquals(Color(0xFFFF4D5E), dark.error.fg)
        assertEquals(Color(0xFF077A3E), light.success.fg)
        assertEquals(Color(0xFF855400), light.warning.fg)
        assertEquals(Color(0xFFE5323F), light.error.fg)
        assertEquals(Color(0xFF2BD67B), dark.positive)
        assertEquals(Color(0xFF077A3E), light.positive)
        assertEquals(Color(0xFFFF6369), dark.negative)
        assertEquals(Color(0xFFC02533), light.negative)
    }

    @Test
    fun allFiveAccentPresetsMatchDarkAndLightValues() {
        assertEquals(Color(0xFF0054FF), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, false).primary)
        assertEquals(Color(0xFF0054FF), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, true).primary)
        assertEquals(Color(0xFF5C93FF), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, true).accentText)
        assertEquals(Color(0xFF0047D9), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, false).accentText)
        assertEquals(Color(0xFF2F6FAE), AlpineAccentPalette.tokens(AlpineAccentSlot.TheraBuddy, false).primary)
        assertEquals(Color(0xFF2F6FD0), AlpineAccentPalette.tokens(AlpineAccentSlot.TheraBuddy, true).primary)
        assertEquals(Color(0xFF8BB8FF), AlpineAccentPalette.tokens(AlpineAccentSlot.TheraBuddy, true).focus)
        assertEquals(Color(0xFF1068E8), AlpineAccentPalette.tokens(AlpineAccentSlot.Fileco, false).primary)
        assertEquals(Color(0xFF3D8BFF), AlpineAccentPalette.tokens(AlpineAccentSlot.Fileco, true).primary)
        assertEquals(Color(0xFF0B0C0E), AlpineAccentPalette.tokens(AlpineAccentSlot.Fileco, true).onPrimary)
        assertEquals(Color(0xFF0054FF), AlpineAccentPalette.tokens(AlpineAccentSlot.Pubdash, false).primary)
        assertEquals(Color(0xFFFFFFFF), AlpineAccentPalette.tokens(AlpineAccentSlot.Pubdash, false).onPrimary)
        assertEquals(Color(0xFF0054FF), AlpineAccentPalette.tokens(AlpineAccentSlot.Pubdash, true).primary)
        assertEquals(Color(0xFFFFFFFF), AlpineAccentPalette.tokens(AlpineAccentSlot.Pubdash, true).onPrimary)
        assertEquals(Color(0xFF0B72C6), AlpineAccentPalette.tokens(AlpineAccentSlot.Everscan, false).primary)
        assertEquals(Color(0xFF38BDF8), AlpineAccentPalette.tokens(AlpineAccentSlot.Everscan, true).primary)
        AlpineAccentSlot.entries.forEach { slot ->
            val dark = AlpineColorScheme.dark(slot)
            val light = AlpineColorScheme.light(slot)
            assertEquals(slot, dark.accentSlot)
            assertEquals(slot, light.accentSlot)
            assertEquals(AlpineAccentPalette.tokens(slot, true), dark.accent)
            assertEquals(AlpineAccentPalette.tokens(slot, false), light.accent)
        }
    }

    @Test
    fun spacingRadiiAndTypographyMatchTheScale() {
        val spacing = AlpineSpacing.Default
        assertEquals(4.dp, spacing.space1)
        assertEquals(8.dp, spacing.space2)
        assertEquals(12.dp, spacing.space3)
        assertEquals(16.dp, spacing.space4)
        assertEquals(20.dp, spacing.space5)
        assertEquals(24.dp, spacing.space6)
        assertEquals(24.dp, spacing.sectionGap)
        assertEquals(32.dp, spacing.space8)
        assertEquals(40.dp, spacing.space10)
        assertEquals(48.dp, spacing.space12)
        assertEquals(48.dp, spacing.minTouchTarget)
        assertTrue(spacing.minTouchTarget >= 48.dp)
        val radii = AlpineRadii.Default
        assertEquals(0.dp, radii.tile)
        assertEquals(6.dp, radii.xs)
        assertEquals(8.dp, radii.sm)
        assertEquals(12.dp, radii.md)
        assertEquals(16.dp, radii.lg)
        assertEquals(20.dp, radii.xl)
        assertEquals(24.dp, radii.sheetTop)
        assertEquals(16.dp, radii.dialog)
        assertEquals(12.dp, radii.toast)
        assertEquals(14.dp, radii.emptyChart)
        assertEquals(10.dp, radii.iconWell)
        assertEquals(999.dp, radii.pill)
        assertEquals(16.dp, radii.concentricOuter(8.dp, 8.dp))
        val type = AlpineTypography.Default
        assertEquals(48.sp, type.display.fontSize)
        assertEquals(32.sp, type.headline.fontSize)
        assertEquals(20.sp, type.titleLarge.fontSize)
        assertEquals(15.sp, type.titleMedium.fontSize)
        assertEquals(15.sp, type.bodyLarge.fontSize)
        assertEquals(13.sp, type.bodyMedium.fontSize)
        assertEquals(15.sp, type.labelLarge.fontSize)
        assertEquals(13.sp, type.labelMedium.fontSize)
        assertEquals(11.sp, type.caption.fontSize)
        assertEquals(14.sp, type.caption.lineHeight)
        assertEquals(0.22.sp, type.caption.letterSpacing)
        assertEquals(13.sp, type.sectionHeader.fontSize)
        assertEquals(18.sp, type.sectionHeader.lineHeight)
        assertEquals(0.13.sp, type.sectionHeader.letterSpacing)
        assertEquals(16.sp, type.appBarTitle.fontSize)
        assertEquals(20.sp, type.appBarTitle.lineHeight)
        assertEquals(11.sp, type.appBarSubtitle.fontSize)
        assertEquals(14.sp, type.appBarSubtitle.lineHeight)
        assertEquals(11.sp, type.nav.fontSize)
        assertEquals(14.sp, type.nav.lineHeight)
        assertEquals(0.11.sp, type.nav.letterSpacing)
        assertEquals(androidx.compose.ui.text.font.FontWeight(650), type.nav.fontWeight)
        assertEquals(52.sp, type.heroNumber.fontSize)
        assertEquals(24.sp, type.tileNumber.fontSize)
        assertEquals(16.sp, type.rowValue.fontSize)
        assertEquals("tnum", type.caption.fontFeatureSettings)
        assertEquals(false, type.caption.platformStyle?.paragraphStyle?.includeFontPadding)
        assertEquals(
            androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
            type.headline.lineHeightStyle?.alignment,
        )
        assertEquals(
            androidx.compose.ui.text.style.LineHeightStyle.Trim.None,
            type.headline.lineHeightStyle?.trim,
        )
        assertEquals("tnum", type.headline.fontFeatureSettings)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk, type.display.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk, type.headline.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk, type.titleLarge.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineSpaceGrotesk, type.monogram.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineManrope, type.bodyLarge.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineManrope, type.appBarTitle.fontFamily)
        assertEquals(com.dolomitebyte.alpine.components.theme.AlpineManrope, type.nav.fontFamily)
        assertEquals(Color(0xFF1C7BF5), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, true).primaryHover)
        assertEquals(Color(0xFF1C7BF5), AlpineAccentPalette.tokens(AlpineAccentSlot.DolomiteByte, false).primaryHover)
        AlpineAccentSlot.entries.forEach { slot ->
            assertTrue(AlpineAccentPalette.tokens(slot, true).primaryHover != Color.Unspecified)
            assertTrue(AlpineAccentPalette.tokens(slot, false).primaryHover != Color.Unspecified)
        }
    }

    @Test
    fun moodScaleIsCalmBlueAndNeverRed() {
        (AlpineMoodScale.light + AlpineMoodScale.dark).forEach { level ->
            assertFalse(alpineMoodColorIsRed(level.container))
            assertTrue(level.level in 1..5)
        }
        assertEquals(5, AlpineMoodScale.light.size)
        assertEquals(5, AlpineMoodScale.dark.size)
        assertEquals(Color(0xFF93C5FD), AlpineMoodScale.light.first().container)
        assertEquals(Color(0xFF0054FF), AlpineMoodScale.light.last().container)
        assertEquals(Color(0xFF93C5FD), AlpineMoodScale.dark.first().container)
        assertEquals(Color(0xFF0054FF), AlpineMoodScale.dark.last().container)
    }
}
