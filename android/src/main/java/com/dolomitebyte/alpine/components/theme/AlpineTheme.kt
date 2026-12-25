package com.dolomitebyte.alpine.components.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalAlpineColors = staticCompositionLocalOf<AlpineColorScheme?> { null }
internal val LocalAlpineAccent = staticCompositionLocalOf { AlpineAccentSlot.DolomiteByte }
internal val LocalAlpineTypography = staticCompositionLocalOf { AlpineTypography.Default }
internal val LocalAlpineSpacing = staticCompositionLocalOf { AlpineSpacing.Default }
internal val LocalAlpineRadii = staticCompositionLocalOf { AlpineRadii.Default }
internal val LocalAlpineDarkTheme = staticCompositionLocalOf<Boolean?> { null }

/**
 * Alpine v2-alpha theme. Neutral surfaces stay shared across apps; [accent] selects
 * the app accent preset. Existing components still accept [darkTheme] so older
 * call sites keep compiling.
 */
@Composable
fun AlpineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: AlpineAccentSlot = AlpineAccentSlot.DolomiteByte,
    content: @Composable () -> Unit,
) {
    val colors = AlpineColorScheme.of(darkTheme, accent)
    CompositionLocalProvider(
        LocalAlpineColors provides colors,
        LocalAlpineAccent provides accent,
        LocalAlpineTypography provides AlpineTypography.Default,
        LocalAlpineSpacing provides AlpineSpacing.Default,
        LocalAlpineRadii provides AlpineRadii.Default,
        LocalAlpineDarkTheme provides darkTheme,
        content = content,
    )
}

/** Accessors for the current Alpine theme values. */
object AlpineThemeTokens {
    val colors: AlpineColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalAlpineColors.current
            ?: AlpineColorScheme.of(isSystemInDarkTheme(), LocalAlpineAccent.current)

    val typography: AlpineTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAlpineTypography.current

    val spacing: AlpineSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAlpineSpacing.current

    val radii: AlpineRadii
        @Composable
        @ReadOnlyComposable
        get() = LocalAlpineRadii.current

    val accent: AlpineAccentSlot
        @Composable
        @ReadOnlyComposable
        get() = LocalAlpineAccent.current
}

/**
 * Resolves colors for a component. An explicit [darkTheme] keeps v0.14.0 behavior.
 * When a surrounding [AlpineTheme] is present and [darkTheme] matches it, the
 * themed accent slot is used.
 */
@Composable
fun alpineColors(darkTheme: Boolean): AlpineColorScheme {
    val provided = LocalAlpineColors.current
    val accent = LocalAlpineAccent.current
    return if (provided != null && provided.dark == darkTheme) {
        provided
    } else {
        AlpineColorScheme.of(darkTheme, accent)
    }
}

@Composable
fun alpineDarkTheme(darkTheme: Boolean? = null): Boolean =
    darkTheme ?: LocalAlpineDarkTheme.current ?: isSystemInDarkTheme()

internal fun Color.disabledTone(): Color = copy(alpha = 0.42f)

internal const val AlpineDisabledAlpha: Float = 0.42f
