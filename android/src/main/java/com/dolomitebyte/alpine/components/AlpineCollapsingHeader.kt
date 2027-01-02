package com.dolomitebyte.alpine.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dolomitebyte.alpine.components.theme.AlpineTypography
import com.dolomitebyte.alpine.components.theme.alpineColors
import com.dolomitebyte.alpine.components.theme.alpineDarkTheme
import com.dolomitebyte.alpine.components.theme.withTabularNumbers
import kotlin.math.roundToInt

/** Test-only status bar height. Production leaves this null and reads the window inset. */
internal val LocalAlpineStatusBarInsetPx = compositionLocalOf<Int?> { null }

@Composable
fun Modifier.alpineStatusBarsPadding(): Modifier {
    val forced = LocalAlpineStatusBarInsetPx.current
    return if (forced != null) {
        padding(top = with(LocalDensity.current) { forced.toDp() })
    } else {
        windowInsetsPadding(WindowInsets.statusBars)
    }
}

/** Maps a scroll offset onto the 40 dp to 70 dp collapse range. */
fun alpineCollapseProgress(scrollOffsetPx: Float, density: Float): Float {
    val start = 40f * density
    val range = 30f * density
    return ((scrollOffsetPx - start) / range).coerceIn(0f, 1f)
}

@Composable
fun rememberAlpineCollapseProgress(scrollState: ScrollState): Float {
    val density = LocalDensity.current
    val start = with(density) { 40.dp.toPx() }
    val range = with(density) { 30.dp.toPx() }
    return ((scrollState.value.toFloat() - start) / range).coerceIn(0f, 1f)
}

@Composable
fun rememberAlpineCollapseProgress(listState: LazyListState): Float {
    if (listState.firstVisibleItemIndex > 0) return 1f
    val density = LocalDensity.current
    val start = with(density) { 40.dp.toPx() }
    val range = with(density) { 30.dp.toPx() }
    return ((listState.firstVisibleItemScrollOffset.toFloat() - start) / range).coerceIn(0f, 1f)
}

/**
 * 56 dp overlay app bar for the DB Metrics collapsing-header pattern.
 * Pair with [AlpineLargeTitleBlock] inside the scrolling content so the large
 * title scrolls away instead of leaving a fixed gap under the bar.
 */
@Composable
fun AlpineCollapsingAppBar(
    title: String,
    collapseProgress: Float,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = alpineDarkTheme(),
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = alpineColors(darkTheme)
    val progress = collapseProgress.coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.canvas)
            .alpineStatusBarsPadding(),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
        ) {
            if (navigationIcon != null) {
                Box(Modifier.align(Alignment.CenterStart)) { navigationIcon() }
            }
            // The large title scrolls under this bar before the 40–70 dp ramp
            // finishes. Fading the bar title with that ramp left it as faint
            // text on the canvas, especially in dark mode. Keep the title at
            // full textPrimary contrast as soon as it is shown.
            if (progress > 0f) {
                AlpineText(
                    text = title,
                    style = AlpineTypography.Default.appBarTitle.copy(textAlign = TextAlign.Center),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 64.dp)
                        .testTag("alpine_shell_collapsed_title")
                        .semantics { heading() },
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
        if (progress > 0f) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .alpha(progress)
                    .background(colors.hairline),
            )
        }
    }
}

/**
 * Large title block placed as the first item in the scrolling column, under a
 * `statusBarsPadding() + 56.dp` spacer that clears [AlpineCollapsingAppBar].
 */
@Composable
fun AlpineLargeTitleBlock(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    statusDot: Color? = null,
    darkTheme: Boolean = alpineDarkTheme(),
) {
    val colors = alpineColors(darkTheme)
    val numeric = title.any { it.isDigit() }
    val largeStyle = if (numeric) {
        AlpineTypography.Default.headline.withTabularNumbers()
    } else {
        AlpineTypography.Default.headline
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 14.dp),
    ) {
        AlpineText(
            text = title,
            style = largeStyle,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { heading() },
            color = colors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Row(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .heightIn(min = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (statusDot != null) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusDot),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                AlpineText(
                    text = subtitle,
                    style = AlpineTypography.Default.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Source-compatible stacked header. The large title now collapses in height as
 * well as alpha. Prefer [AlpineCollapsingAppBar] plus [AlpineLargeTitleBlock]
 * for zero-gap scrolling.
 */
@Composable
fun AlpineCollapsingHeader(
    title: String,
    modifier: Modifier = Modifier,
    collapseProgress: Float = 0f,
    scrollOffsetPx: Float? = null,
    darkTheme: Boolean = alpineDarkTheme(),
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val density = LocalDensity.current.density
    val progress = (scrollOffsetPx?.let { alpineCollapseProgress(it, density) } ?: collapseProgress)
        .coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        AlpineCollapsingAppBar(
            title = title,
            collapseProgress = progress,
            darkTheme = darkTheme,
            navigationIcon = navigationIcon,
            actions = actions,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .clipToBounds()
                .alpha(1f - progress)
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val height = (placeable.height * (1f - progress)).roundToInt().coerceAtLeast(0)
                    layout(placeable.width, height) {
                        placeable.placeRelative(0, 0)
                    }
                },
        ) {
            AlpineLargeTitleBlock(title = title, darkTheme = darkTheme)
        }
    }
}
