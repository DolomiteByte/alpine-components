package com.dolomitebyte.alpine.components.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The five DolomiteByte app accent presets used by [AlpineTheme]. */
enum class AlpineAccentSlot {
    DolomiteByte,
    TheraBuddy,
    Fileco,
    Pubdash,
    Everscan,
}

/** Accent colors for one [AlpineAccentSlot] in one theme mode. */
@Immutable
data class AlpineAccentTokens(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val accentText: Color,
    val focus: Color,
    val primaryHover: Color = primary,
)

internal object AlpineAccentPalette {
    fun tokens(slot: AlpineAccentSlot, dark: Boolean): AlpineAccentTokens = when (slot) {
        AlpineAccentSlot.DolomiteByte -> if (dark) {
            AlpineAccentTokens(
                primary = Color(0xFF0054FF),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFF0F2544),
                onPrimaryContainer = Color(0xFF33D5EB),
                accentText = Color(0xFF33D5EB),
                focus = Color(0xFF33D5EB),
                primaryHover = Color(0xFF1C7BF5),
            )
        } else {
            AlpineAccentTokens(
                primary = Color(0xFF0054FF),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE6EEFF),
                onPrimaryContainer = Color(0xFF003CB8),
                accentText = Color(0xFF0054FF),
                focus = Color(0xFF0054FF),
                primaryHover = Color(0xFF1C7BF5),
            )
        }
        AlpineAccentSlot.TheraBuddy -> if (dark) {
            AlpineAccentTokens(
                primary = Color(0xFF2F6FD0),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFF16233A),
                onPrimaryContainer = Color(0xFF8BB8FF),
                accentText = Color(0xFF8BB8FF),
                focus = Color(0xFF8BB8FF),
                primaryHover = Color(0xFF3D7FDC),
            )
        } else {
            AlpineAccentTokens(
                primary = Color(0xFF2F6FAE),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE8F0F9),
                onPrimaryContainer = Color(0xFF215789),
                accentText = Color(0xFF215789),
                focus = Color(0xFF2F6FAE),
                primaryHover = Color(0xFF3A7FBE),
            )
        }
        AlpineAccentSlot.Fileco -> if (dark) {
            AlpineAccentTokens(
                primary = Color(0xFF3D8BFF),
                onPrimary = Color(0xFF0B0C0E),
                primaryContainer = Color(0xFF112442),
                onPrimaryContainer = Color(0xFF8CB9FF),
                accentText = Color(0xFF6BA8FF),
                focus = Color(0xFF6BA8FF),
                primaryHover = Color(0xFF5A9CFF),
            )
        } else {
            AlpineAccentTokens(
                primary = Color(0xFF1068E8),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE7F0FE),
                onPrimaryContainer = Color(0xFF0C4BB0),
                accentText = Color(0xFF1068E8),
                focus = Color(0xFF1068E8),
                primaryHover = Color(0xFF2A7AF0),
            )
        }
        AlpineAccentSlot.Pubdash -> if (dark) {
            AlpineAccentTokens(
                primary = Color(0xFF0054FF),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFF102344),
                onPrimaryContainer = Color(0xFF93C5FD),
                accentText = Color(0xFF60A5FA),
                focus = Color(0xFF60A5FA),
                primaryHover = Color(0xFF1C7BF5),
            )
        } else {
            AlpineAccentTokens(
                primary = Color(0xFF0054FF),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE6EFFE),
                onPrimaryContainer = Color(0xFF0042A3),
                accentText = Color(0xFF005CE0),
                focus = Color(0xFF005CE0),
                primaryHover = Color(0xFF1C7BF5),
            )
        }
        AlpineAccentSlot.Everscan -> if (dark) {
            AlpineAccentTokens(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF0B0C0E),
                primaryContainer = Color(0xFF0D293B),
                onPrimaryContainer = Color(0xFF7DD3FC),
                accentText = Color(0xFF38BDF8),
                focus = Color(0xFF38BDF8),
                primaryHover = Color(0xFF5CCAF9),
            )
        } else {
            AlpineAccentTokens(
                primary = Color(0xFF0B72C6),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE6F4FC),
                onPrimaryContainer = Color(0xFF08528F),
                accentText = Color(0xFF0B72C6),
                focus = Color(0xFF0B72C6),
                primaryHover = Color(0xFF1A84D6),
            )
        }
    }
}
